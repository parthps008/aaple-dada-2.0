import os
import sys
import io
import base64
import datetime
import requests
from PIL import Image
from google.oauth2 import service_account
from google.auth.transport.requests import Request

sys.stdout.reconfigure(encoding="utf-8")
sys.stderr.reconfigure(encoding="utf-8")

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(BASE_DIR, "backend"))

import database
from config import settings

def encode_image_base64(path: str, max_width: int = 900, quality: int = 78) -> str:
    if not os.path.exists(path):
        return ""
    with Image.open(path) as img:
        if img.mode in ("RGBA", "P"):
            bg = Image.new("RGB", img.size, (255, 255, 255))
            if img.mode == "RGBA":
                bg.paste(img, mask=img.split()[3])
            else:
                bg.paste(img)
            img = bg
        else:
            img = img.convert("RGB")
        if img.width > max_width:
            ratio = max_width / float(img.width)
            new_h = int(img.height * ratio)
            img = img.resize((max_width, new_h), Image.Resampling.LANCZOS)
        buf = io.BytesIO()
        img.save(buf, format="JPEG", quality=quality, optimize=True)
        return base64.b64encode(buf.getvalue()).decode("ascii")

def deploy_firestore_rules():
    rules_path = os.path.join(BASE_DIR, "firestore.rules")
    with open(rules_path, "r", encoding="utf-8") as f:
        rules_content = f.read()

    creds = service_account.Credentials.from_service_account_file(
        settings.FIREBASE_CREDENTIALS_PATH,
        scopes=["https://www.googleapis.com/auth/cloud-platform", "https://www.googleapis.com/auth/firebase"],
    )
    creds.refresh(Request())
    headers = {"Authorization": f"Bearer {creds.token}", "Content-Type": "application/json"}

    r1 = requests.post(
        f"https://firebaserules.googleapis.com/v1/projects/{settings.FIREBASE_PROJECT_ID}/rulesets",
        headers=headers,
        json={"source": {"files": [{"name": "firestore.rules", "content": rules_content}]}},
        timeout=15,
    )
    if r1.status_code != 200:
        raise RuntimeError(f"Failed creating ruleset: {r1.status_code} {r1.text}")
    rs_name = r1.json()["name"]
    r2 = requests.patch(
        f"https://firebaserules.googleapis.com/v1/projects/{settings.FIREBASE_PROJECT_ID}/releases/cloud.firestore",
        headers=headers,
        json={"release": {"name": f"projects/{settings.FIREBASE_PROJECT_ID}/releases/cloud.firestore", "rulesetName": rs_name}},
        timeout=15,
    )
    if r2.status_code != 200:
        raise RuntimeError(f"Failed releasing ruleset: {r2.status_code} {r2.text}")
    print(f"[OK] Firestore schema rules deployed: {rs_name}")

def main():
    deploy_firestore_rules()
    database.init_db()
    db = database.firestore_db
    if not database.is_firebase_active or not db:
        raise RuntimeError("Firestore not connected")

    now_str = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")

    # 1. Clean synthetic QA test records while preserving genuine user records
    test_phones = {"9822030209", "9822030518", "9822031413", "9822031536", "9876543210"}
    deleted_complaint_ids = set()

    for doc in db.collection("complaints").stream():
        d = doc.to_dict()
        phone = str(d.get("citizen_phone", ""))
        email = str(d.get("citizen_email", ""))
        photo = str(d.get("photo_url", ""))
        if phone in test_phones or email == "sachin@test.com" or "test_photo" in photo:
            deleted_complaint_ids.add(doc.id)
            doc.reference.delete()
            print(f"[CLEAN] Removed test complaint {doc.id}")
        else:
            # Attach real compressed photo_base64 if uploaded locally and missing in Firestore
            update_fields = {}
            if photo.startswith("/uploads/") and not d.get("photo_base64"):
                local_path = os.path.join(BASE_DIR, photo.lstrip("/").replace("/", os.sep))
                b64 = encode_image_base64(local_path, max_width=800, quality=75)
                if b64:
                    update_fields["photo_base64"] = b64
            if "assigned_to" not in d:
                update_fields["assigned_to"] = "जनसंपर्क कार्यालय टीम (विटा)"
            if "source_platform" not in d:
                update_fields["source_platform"] = "web"
            if update_fields:
                doc.reference.update(update_fields)
                print(f"[SYNC] Enriched genuine complaint {doc.id}")

    for doc in db.collection("users").stream():
        if doc.id in test_phones:
            doc.reference.delete()
            print(f"[CLEAN] Removed test user {doc.id}")

    for doc in db.collection("smtp_logs").stream():
        d = doc.to_dict()
        if d.get("complaint_id") in deleted_complaint_ids:
            doc.reference.delete()
            print(f"[CLEAN] Removed test smtp_log {doc.id}")

    # Sync any missing genuine SQLite users (e.g., 9404592875 parth) to Firestore
    conn = database.get_sqlite_conn()
    sq_users = conn.cursor().execute("SELECT * FROM users").fetchall()
    for row in sq_users:
        u = dict(row)
        uname = u.get("username", "")
        if uname and uname not in test_phones:
            ref = db.collection("users").document(uname)
            if not ref.get().exists:
                u["id"] = uname
                ref.set(u)
                print(f"[SYNC] Migrated genuine SQLite user {uname} ({u.get('full_name')}) to Firestore")
    conn.close()

    # Clean up test_photo files on disk
    uploads_dir = settings.UPLOADS_DIR
    for fname in os.listdir(uploads_dir):
        if "test_photo" in fname:
            os.remove(os.path.join(uploads_dir, fname))
            print(f"[CLEAN] Deleted local test upload {fname}")

    # 2. Seed portal_config/main dynamically
    logo_b64 = encode_image_base64(os.path.join(BASE_DIR, "assets", "media_1791609554510.png"), max_width=512, quality=85)
    db.collection("portal_config").document("main").set({
        "app_name": "आपला दादा",
        "app_subtitle": "नागरी तक्रार निवारण कक्ष • विटा-खानापूर",
        "leader_name": "मा. श्री. वैभव (दादा) पाटील",
        "leader_title": "लोकनेते • विटा-खानापूर विधानसभा मतदारसंघ",
        "leader_party": "भारतीय जनता पार्टी (BJP)",
        "leader_office": "जनसंपर्क कार्यालय, शिवाजी चौक, विटा - ४१५३११",
        "leader_quote": "विटा-खानापूर मतदारसंघातील प्रत्येक नागरिकाच्या अडचणी सोडवणे, मूलभूत नागरी सुविधा उपलब्ध करून देणे आणि पारदर्शक कारभार हेच आमचे ध्येय आहे.",
        "leader_logo_base64": logo_b64,
        "helpline_1": "02347270000",
        "helpline_2": "+919822000000",
        "helpline_display": "०२३४७ २७०००० / +९१ ९८२२० ०००००",
        "office_email": settings.OFFICE_NOTIFICATION_EMAIL or "sagareparth@gmail.com",
        "backend_api_url": "",
        "response_sla_label": "२४ तास",
        "transparency_label": "१००%",
        "road_km_metric": "१५०+",
        "villages_metric": "४५+",
        "commitment_metric": "१००%",
        "updated_at": now_str,
    }, merge=True)
    print("[SEED] portal_config/main ready")

    # 3. Seed dynamic categories collection
    categories = [
        {"id": "cat_roads", "name": "रस्ते दुरुस्ती व खड्डे", "description": "रस्त्यांवरील खड्डे, डांबरीकरण, गतिरोधक", "icon_key": "roads", "color_hex": "#EA580C", "sort_order": 1, "is_active": True},
        {"id": "cat_water", "name": "पाणी पुरवठा व गळती", "description": "पिण्याचे पाणी, पाईपलाईन गळती, टंचाई", "icon_key": "water", "color_hex": "#0284C7", "sort_order": 2, "is_active": True},
        {"id": "cat_municipality", "name": "नगरपालिका / ग्रामपंचायत", "description": "नागरी सुविधा, दाखले, ड्रेनेज, विकासकामे", "icon_key": "municipality", "color_hex": "#475569", "sort_order": 3, "is_active": True},
        {"id": "cat_electricity", "name": "वीज पुरवठा व पथदिवे", "description": "पथदिवे बंद, ट्रान्सफॉर्मर, वीज खंडित", "icon_key": "electricity", "color_hex": "#D97706", "sort_order": 4, "is_active": True},
        {"id": "cat_schemes", "name": "शासकीय योजना", "description": "लाडकी बहीण, शेतकरी सन्मान, घरकुल, इ.", "icon_key": "schemes", "color_hex": "#4F46E5", "sort_order": 5, "is_active": True},
        {"id": "cat_sanitation", "name": "कचरा व स्वच्छता", "description": "कचराकुंडी सफाई, नियमित घंटागाडी", "icon_key": "sanitation", "color_hex": "#059669", "sort_order": 6, "is_active": True},
        {"id": "cat_other", "name": "इतर सार्वजनिक समस्या", "description": "इतर कोणत्याही स्थानिक अडचणी", "icon_key": "other", "color_hex": "#7C3AED", "sort_order": 7, "is_active": True},
    ]
    for c in categories:
        db.collection("categories").document(c["id"]).set(c, merge=True)
    print(f"[SEED] {len(categories)} dynamic categories synced")

    # 4. Seed dynamic wards collection
    wards = [
        {"id": "ward_01", "name": "प्रभाग क्र. १ - विटा शहर (शिवाजी चौक / बाजारपेठ)", "zone": "विटा शहर", "sort_order": 1, "is_active": True},
        {"id": "ward_02", "name": "प्रभाग क्र. २ - विटा शहर (बस स्टँड परिसर / नेहरूनगर)", "zone": "विटा शहर", "sort_order": 2, "is_active": True},
        {"id": "ward_03", "name": "प्रभाग क्र. ३ - विटा शहर (सोनार गल्ली / जुना विटा)", "zone": "विटा शहर", "sort_order": 3, "is_active": True},
        {"id": "ward_04", "name": "प्रभाग क्र. ४ - विटा शहर (शांतीनगर / कॉलेज परिसर)", "zone": "विटा शहर", "sort_order": 4, "is_active": True},
        {"id": "ward_05", "name": "प्रभाग क्र. ५ - विटा शहर (आदर्श नगर / उद्योग वसाहत)", "zone": "विटा शहर", "sort_order": 5, "is_active": True},
        {"id": "ward_06", "name": "खानापूर शहर व परिसर", "zone": "खानापूर", "sort_order": 6, "is_active": True},
        {"id": "ward_07", "name": "भाळवणी गाव परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 7, "is_active": True},
        {"id": "ward_08", "name": "भिवघाट परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 8, "is_active": True},
        {"id": "ward_09", "name": "लेंगरे गाव परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 9, "is_active": True},
        {"id": "ward_10", "name": "करंजे परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 10, "is_active": True},
        {"id": "ward_11", "name": "बांबवडे गाव परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 11, "is_active": True},
        {"id": "ward_12", "name": "घोगाव परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 12, "is_active": True},
        {"id": "ward_13", "name": "तांबवे परिसर", "zone": "खानापूर ग्रामीण", "sort_order": 13, "is_active": True},
        {"id": "ward_14", "name": "इतर ग्रामीण भाग (विटा-खानापूर)", "zone": "ग्रामीण", "sort_order": 14, "is_active": True},
    ]
    for w in wards:
        db.collection("wards").document(w["id"]).set(w, merge=True)
    print(f"[SEED] {len(wards)} dynamic wards synced")

    # 5. Seed dynamic works collection (with compressed image_base64 so images live in Firebase!)
    works = [
        {
            "id": "work_1",
            "title": "स्वच्छ व सुंदर विटा-खानापूर अभियान आणि नागरी पाहणी दौरा",
            "category": "नागरी सुविधा व स्वच्छता",
            "filter_tag": "नागरी सुविधा",
            "image": "/assets/media_1791609658536.jpg",
            "image_base64": encode_image_base64(os.path.join(BASE_DIR, "assets", "media_1791609658536.jpg"), max_width=900, quality=76),
            "date": "ऑक्टोबर २०२५",
            "location": "विटा शहर मुख्य रस्ते व प्रभाग परिसर",
            "observation": "विटा-खानापूर शहरातील रस्ते, चौक आणि नागरी वस्त्यांची प्रत्यक्ष जागेवर जाऊन पाहणी करताना मा. लोकनेते वैभव (दादा) पाटील. रस्त्यांची स्वच्छता, कचरा व्यवस्थापन आणि नागरिकांना भेडसावणाऱ्या समस्या स्वतः पायी फिरून जाणून घेतल्या. स्थानिक नागरिक आणि स्वच्छता कर्मचाऱ्यांशी थेट संवाद साधून तातडीने कामाला लागण्याचे निर्देश दिले.",
            "impact": "५०+ किमी परिसर स्वच्छता व पाहणी",
            "highlights": [
                "प्रभागातील नागरी सुविधांची प्रत्यक्ष जागेवर जाऊन पाहणी",
                "स्थानिक नागरिकांशी थेट संवाद व तक्रारींचे जागीच निवारण",
                "स्वच्छता कर्मचाऱ्यांना आवश्यक साधने आणि पाठबळ",
                "कचराकुंडी मुक्त परिसर व नियमित घंटागाडीची सोय"
            ],
            "sort_order": 1,
            "is_active": True,
            "created_at": now_str,
        },
        {
            "id": "work_2",
            "title": "युवा सक्षमीकरण व राष्ट्रीय सेवा योजना (NSS) संवाद शिबीर",
            "category": "युवक सक्षमीकरण व शिक्षण",
            "filter_tag": "युवक व शिक्षण",
            "image": "/assets/media_1791609658546.jpg",
            "image_base64": encode_image_base64(os.path.join(BASE_DIR, "assets", "media_1791609658546.jpg"), max_width=900, quality=76),
            "date": "डिसेंबर २०२५",
            "location": "आदर्श इन्स्टिट्यूट ऑफ टेक्नॉलॉजी (AITRC), विटा",
            "observation": "विटा येथील आदर्श इन्स्टिट्यूट ऑफ टेक्नॉलॉजी अँड रिसर्च सेंटर (AITRC) मधील राष्ट्रीय सेवा योजना शिबिरामध्ये शेकडो तरुण-तरुणींशी संवाद साधताना मा. वैभव दादा. श्रमदान, तंत्रज्ञान आणि युवकांची ऊर्जा यातूनच विटा-खानापूरचा विकास साधता येईल हा विचार मांडला व करिअर मार्गदर्शनाची हमी दिली.",
            "impact": "१,२००+ विद्यार्थ्यांशी थेट संवाद",
            "highlights": [
                "विटा परिसरातील उच्च व तंत्रशिक्षणाचा दर्जा उंचावण्यास प्राधान्य",
                "राष्ट्रीय सेवा योजना (NSS) उपक्रमांना आर्थिक व सामाजिक बळ",
                "ग्रामीण भागातील विद्यार्थ्यांसाठी स्पर्धा परीक्षा व करिअर मार्गदर्शन"
            ],
            "sort_order": 2,
            "is_active": True,
            "created_at": now_str,
        },
        {
            "id": "work_3",
            "title": "भव्य विद्यार्थी श्रमदान, वृक्षारोपण व पर्यावरण संवर्धन अभियान",
            "category": "पर्यावरण व श्रमदान",
            "filter_tag": "पर्यावरण",
            "image": "/assets/media_1791609658578.jpg",
            "image_base64": encode_image_base64(os.path.join(BASE_DIR, "assets", "media_1791609658578.jpg"), max_width=900, quality=76),
            "date": "जानेवारी २०२६",
            "location": "विटा ग्रामीण परिसर व महाविद्यालय संकुल",
            "observation": "शेकडो महाविद्यालयीन विद्यार्थी आणि स्वयंसेवकांच्या उत्स्फूर्त सहभागाने आयोजित भव्य श्रमदान आणि वृक्षारोपण अभियानात सहभागी झालेले मा. वैभव दादा. स्वतः स्वच्छता व वृक्षारोपण करून विटा परिसर स्वच्छ, सुंदर आणि हरित बनवण्याचा दृढ संकल्प केला.",
            "impact": "५००+ वृक्षारोपण व श्रमदान सुशोभीकरण",
            "highlights": [
                "शेकडो महाविद्यालयीन तरुणांचा प्रत्यक्ष मोहिमेमध्ये सक्रिय सहभाग",
                "स्वच्छता स्वयंसेवकांचा दादांच्या हस्ते जाहीर गौरव व सत्कार",
                "ग्रामीण आणि शहराच्या सीमाभागात हरित पट्टा निर्मिती"
            ],
            "sort_order": 3,
            "is_active": True,
            "created_at": now_str,
        },
        {
            "id": "work_4",
            "title": "राष्ट्रीय पातळीवर ऐतिहासिक गौरव - मा. राष्ट्रपतींच्या हस्ते सन्मान",
            "category": "राष्ट्रीय गौरव व सन्मान",
            "filter_tag": "राष्ट्रीय सन्मान",
            "image": "/assets/media_1791609675057.jpg",
            "image_base64": encode_image_base64(os.path.join(BASE_DIR, "assets", "media_1791609675057.jpg"), max_width=900, quality=78),
            "date": "विशेष राष्ट्रीय पुरस्कार सोहळा",
            "location": "नवी दिल्ली (राष्ट्रीय सोहळा)",
            "observation": "विटा-खानापूरच्या विकासातील अलौकिक कार्य आणि अविरत लोकसेवेची देशाच्या सर्वोच्च स्तरावर झालेली गौरवशाली नोंद! भारताचे तत्कालीन महामहीम राष्ट्रपती मा. रामनाथ कोविंद यांच्या शुभहस्ते नवी दिल्ली येथे विशेष राष्ट्रीय पुरस्कार व सन्मानपत्र स्वीकारताना मा. वैभव (दादा) पाटील आणि सहकारी.",
            "impact": "विटा-खानापूरच्या जनसेवेला सर्वोच्च राष्ट्रीय मान्यता",
            "highlights": [
                "ग्रामीण विकास, समाजसेवा आणि उत्कृष्ट नागरी नेतृत्वाची राष्ट्रीय पावती",
                "महामहीम राष्ट्रपती महोदयांकडून पाठीवर शाबासकीची थाप",
                "विटा-खानापूरच्या जनतेच्या विश्वासाला मिळालेला सर्वोच्च बहुमान"
            ],
            "sort_order": 4,
            "is_active": True,
            "created_at": now_str,
        },
    ]
    for w in works:
        db.collection("works").document(w["id"]).set(w, merge=True)
    print(f"[SEED] {len(works)} dynamic Dada works synced with Firestore images")

    # 6. Seed dynamic remark templates
    templates = [
        {"id": "rem_1", "text": "मा. वैभव दादांच्या सूचनेनुसार प्रत्यक्ष कार्यवाही पूर्ण झाली असून तक्रार निकाली काढण्यात आली आहे.", "sort_order": 1},
        {"id": "rem_2", "text": "प्रत्यक्ष डांबरीकरण व रस्ता दुरुस्ती काम पूर्ण करण्यात आले आहे.", "sort_order": 2},
        {"id": "rem_3", "text": "जलवाहिनी गळती दुरुस्त करण्यात आली असून पिण्याच्या पाण्याचा पुरवठा सुरळीत सुरू झाला आहे.", "sort_order": 3},
        {"id": "rem_4", "text": "नवीन एलईडी पथदिवे बसवून प्रकाश व्यवस्था पूर्ववत करण्यात आली आहे.", "sort_order": 4},
        {"id": "rem_5", "text": "परिसरातील कचराकुंडी व गटारांची संपूर्ण स्वच्छता पूर्ण करण्यात आली आहे.", "sort_order": 5},
        {"id": "rem_6", "text": "संबंधित शासकीय योजनेच्या लाभासाठी अर्ज मंजूर करून पुढील कार्यवाही पूर्ण केली आहे.", "sort_order": 6},
    ]
    for t in templates:
        db.collection("remark_templates").document(t["id"]).set(t, merge=True)
    print(f"[SEED] {len(templates)} dynamic remark templates synced")

    # 7. Sync admin_tasks collection from existing pending complaints if empty
    existing_tasks = list(db.collection("admin_tasks").limit(1).stream())
    if not existing_tasks:
        pending_comps = [c.to_dict() for c in db.collection("complaints").stream() if c.to_dict().get("status") != "निकाली काढली"]
        created_count = 0
        for comp in pending_comps:
            tid = f"TASK-{comp['id']}"
            db.collection("admin_tasks").document(tid).set({
                "id": tid,
                "title": f"प्रभाग पाहणी व कार्यवाही: {comp.get('title', 'नागरी समस्या')}",
                "description": f"{comp.get('ward_village', '')} ({comp.get('address', '')}) येथील तक्रार #{comp['id']} साठी प्रत्यक्ष जागेवर जाऊन निवारण करणे.",
                "linked_complaint_id": comp["id"],
                "ward_village": comp.get("ward_village", ""),
                "assigned_worker": "प्रभाग प्रमुख (विटा कार्यालय टीम)",
                "due_date": datetime.date.today().strftime("%Y-%m-%d"),
                "priority": comp.get("priority", "सर्वसाधारण"),
                "status": "प्रलंबित",
                "created_at": now_str,
                "updated_at": now_str,
            })
            created_count += 1
        print(f"[SEED] {created_count} live admin tasks created from pending complaints")

    print("\n[SUCCESS] Dynamic Firestore migration completed cleanly!")

if __name__ == "__main__":
    main()
