from fastapi import FastAPI, Depends, HTTPException, UploadFile, File, Form, Query, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from fastapi.responses import JSONResponse, FileResponse, HTMLResponse
import os
import shutil
import datetime
import random
from typing import Optional, List
from pydantic import BaseModel

from config import settings
from database import (
    init_db,
    hash_password,
    get_user_by_identifier,
    save_new_user,
    save_complaint,
    get_complaint_by_id,
    list_complaints_filtered,
    update_complaint_record,
    get_stats_summary,
    fetch_recent_smtp_logs,
    get_portal_config,
    save_portal_config,
    list_dynamic_collection,
    upsert_dynamic_doc,
    delete_dynamic_doc,
    list_all_users,
)
from email_service import send_complaint_email, generate_complaint_email_html
import io
import base64
from PIL import Image

# Initialize Database / Firebase
init_db()

app = FastAPI(
    title=settings.APP_NAME,
    description="आपला दादा - लोकनेते मा. श्री. वैभव (दादा) पाटील नागरी तक्रार निवारण कक्ष",
    version="2.0.0"
)

@app.get("/api/health")
def health_check():
    return {
        "status": "ok",
        "app": settings.APP_NAME,
        "timestamp": datetime.datetime.now().isoformat()
    }

# Enable CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Mount media and built asset directories
FRONTEND_DIST = os.path.join(settings.BASE_DIR, "frontend", "dist")
FRONTEND_ASSETS = os.path.join(FRONTEND_DIST, "assets")

if os.path.exists(FRONTEND_ASSETS):
    app.mount("/assets", StaticFiles(directory=FRONTEND_ASSETS), name="assets")
else:
    app.mount("/assets", StaticFiles(directory=settings.ASSETS_DIR), name="assets")

app.mount("/uploads", StaticFiles(directory=settings.UPLOADS_DIR), name="uploads")

# Pydantic Models
class LoginRequest(BaseModel):
    username_or_mobile: str
    password: str

class RegisterRequest(BaseModel):
    full_name: str
    mobile: str
    ward_village: str
    password: str
    email: Optional[str] = None

class StatusUpdateRequest(BaseModel):
    status: str
    admin_remarks: str
    assigned_to: Optional[str] = "जनसंपर्क कार्यालय टीम (विटा)"

class DynamicItemRequest(BaseModel):
    id: Optional[str] = ""
    data: dict

# ----------------- Dynamic Bootstrap Route -----------------
@app.get("/api/bootstrap")
def get_portal_bootstrap():
    config = get_portal_config()
    categories = [c for c in list_dynamic_collection("categories", "sort_order") if c.get("is_active", True)]
    wards = [w for w in list_dynamic_collection("wards", "sort_order") if w.get("is_active", True)]
    works = [w for w in list_dynamic_collection("works", "sort_order") if w.get("is_active", True)]
    remark_templates = list_dynamic_collection("remark_templates", "sort_order")
    stats = get_stats_summary()
    return {
        "config": config,
        "categories": categories,
        "wards": wards,
        "works": works,
        "remark_templates": remark_templates,
        "stats": stats,
    }

# ----------------- Authentication Routes -----------------
@app.post("/api/auth/login")
def login(req: LoginRequest):
    clean_username = req.username_or_mobile.strip()
    clean_password = req.password.strip()

    # Check if admin login
    if clean_username.lower() in ["admin", settings.ADMIN_USERNAME.lower()]:
        admin_user = get_user_by_identifier(settings.ADMIN_USERNAME)
        is_admin_valid = (
            clean_password == settings.ADMIN_PASSWORD
            or (admin_user and admin_user.get("password_hash") == hash_password(clean_password))
        )
        if is_admin_valid:
            return {
                "success": True,
                "role": "admin",
                "user": {
                    "id": admin_user.get("id", settings.ADMIN_USERNAME) if admin_user else settings.ADMIN_USERNAME,
                    "username": settings.ADMIN_USERNAME,
                    "full_name": admin_user.get("full_name", settings.ADMIN_NAME) if admin_user else settings.ADMIN_NAME,
                    "mobile": admin_user.get("mobile", "9822000000") if admin_user else "9822000000",
                    "role": "admin"
                }
            }
        else:
            raise HTTPException(status_code=401, detail="अवैध प्रशासक युझरनेम किंवा पासवर्ड.")

    # Citizen login by mobile or username
    user_record = get_user_by_identifier(clean_username)
    if user_record:
        if user_record.get("password_hash") == hash_password(clean_password):
            return {
                "success": True,
                "role": user_record.get("role", "client"),
                "user": {
                    "id": user_record.get("id"),
                    "username": user_record.get("username"),
                    "full_name": user_record.get("full_name"),
                    "mobile": user_record.get("mobile"),
                    "email": user_record.get("email", ""),
                    "ward_village": user_record.get("ward_village", ""),
                    "role": user_record.get("role", "client")
                }
            }
        else:
            raise HTTPException(status_code=401, detail="पासवर्ड चुकीचा आहे.")
    else:
        raise HTTPException(status_code=404, detail="हा मोबाईल क्रमांक किंवा नाव नोंदणीकृत नाही. कृपया प्रथम नवीन नोंदणी करा.")

@app.post("/api/auth/register")
def register(req: RegisterRequest):
    if len(req.mobile.strip()) < 10:
        raise HTTPException(status_code=400, detail="कृपया वैध १० अंकी मोबाईल क्रमांक प्रविष्ट करा.")

    # Check if mobile already exists
    existing_user = get_user_by_identifier(req.mobile.strip())
    if existing_user:
        raise HTTPException(status_code=400, detail="हा मोबाईल क्रमांक आधीच नोंदणीकृत आहे. कृपया थेट लॉगिन करा.")
        
    now_str = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    user_data = {
        "username": req.mobile.strip(),
        "password_hash": hash_password(req.password),
        "full_name": req.full_name.strip(),
        "mobile": req.mobile.strip(),
        "email": req.email.strip() if req.email else "",
        "ward_village": req.ward_village.strip(),
        "role": "client",
        "created_at": now_str
    }
    
    saved = save_new_user(user_data)
    return {
        "success": True,
        "message": "नोंदणी यशस्वीरीत्या पूर्ण झाली!",
        "user": {
            "id": saved.get("id"),
            "username": saved["username"],
            "full_name": saved["full_name"],
            "mobile": saved["mobile"],
            "email": saved.get("email", ""),
            "ward_village": saved.get("ward_village", ""),
            "role": "client"
        }
    }

# ----------------- Complaints (तक्रारी) Routes -----------------
@app.post("/api/complaints")
async def create_complaint(
    citizen_name: str = Form(...),
    citizen_phone: str = Form(...),
    citizen_email: Optional[str] = Form(""),
    category: str = Form(...),
    sub_category: Optional[str] = Form(""),
    ward_village: str = Form(...),
    address: str = Form(...),
    title: str = Form(...),
    description: str = Form(...),
    priority: str = Form("सर्वसाधारण"),
    user_id: Optional[str] = Form(None),
    photo: Optional[UploadFile] = File(None)
):
    # Save photo if uploaded + compress photo_base64 for mobile APK compatibility
    photo_url = ""
    photo_base64 = ""
    if photo and photo.filename:
        filename = f"{datetime.datetime.now().strftime('%Y%m%d%H%M%S')}_{photo.filename.replace(' ', '_')}"
        file_path = os.path.join(settings.UPLOADS_DIR, filename)
        with open(file_path, "wb") as buffer:
            shutil.copyfileobj(photo.file, buffer)
        photo_url = f"/uploads/{filename}"
        try:
            with Image.open(file_path) as img:
                img = img.convert("RGB")
                if img.width > 900:
                    img = img.resize((900, int(img.height * (900 / float(img.width)))), Image.Resampling.LANCZOS)
                buf = io.BytesIO()
                img.save(buf, format="JPEG", quality=75, optimize=True)
                photo_base64 = base64.b64encode(buf.getvalue()).decode("ascii")
        except Exception:
            pass
        
    # Generate unique complaint ID: AD-YYYY-RANDOM
    random_digits = random.randint(1000, 9999)
    current_year = datetime.datetime.now().year
    complaint_id = f"AD-{current_year}-{random_digits}"
    now_str = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    
    complaint_dict = {
        "id": complaint_id,
        "user_id": user_id or citizen_phone,
        "citizen_name": citizen_name.strip(),
        "citizen_phone": citizen_phone.strip(),
        "citizen_email": citizen_email.strip() if citizen_email else "",
        "category": category.strip(),
        "sub_category": sub_category.strip() if sub_category else "",
        "ward_village": ward_village.strip(),
        "address": address.strip(),
        "title": title.strip(),
        "description": description.strip(),
        "priority": priority,
        "photo_url": photo_url,
        "photo_base64": photo_base64,
        "status": "प्रलंबित",
        "admin_remarks": "",
        "assigned_to": "जनसंपर्क कार्यालय टीम (विटा)",
        "email_status": "pending",
        "created_at": now_str,
        "updated_at": now_str,
        "resolved_at": None,
        "source_platform": "web"
    }
    
    # Save complaint
    save_complaint(complaint_dict)

    # Create linked admin task in Firestore
    try:
        upsert_dynamic_doc("admin_tasks", f"TASK-{complaint_id}", {
            "id": f"TASK-{complaint_id}",
            "title": f"तक्रार निवारण: {title.strip()}",
            "description": f"{ward_village.strip()} ({address.strip()}) — {description.strip()}",
            "linked_complaint_id": complaint_id,
            "ward_village": ward_village.strip(),
            "assigned_worker": "प्रभाग प्रमुख (विटा कार्यालय टीम)",
            "due_date": datetime.date.today().strftime("%Y-%m-%d"),
            "priority": priority,
            "status": "प्रलंबित",
            "created_at": now_str,
            "updated_at": now_str,
        })
    except Exception:
        pass
    
    # Trigger SMTP notification email to Vaibhav Dada's Office
    email_result = send_complaint_email(complaint_dict)
    
    return {
        "success": True,
        "message": "तक्रार यशस्वीरित्या नोंदवली गेली आहे. मा. वैभव दादांच्या जनसंपर्क कार्यालयास अधिकृत ईमेल सूचना पाठवली गेली आहे.",
        "complaint_id": complaint_id,
        "email_delivery": email_result,
        "complaint": complaint_dict
    }

@app.get("/api/complaints")
def list_complaints(
    user_id: Optional[str] = Query(None),
    citizen_phone: Optional[str] = Query(None),
    status: Optional[str] = Query(None),
    category: Optional[str] = Query(None),
    search: Optional[str] = Query(None),
    all_records: bool = Query(False)
):
    complaints = list_complaints_filtered(
        user_id=user_id,
        citizen_phone=citizen_phone,
        status=status,
        category=category,
        search=search,
        all_records=all_records
    )
    return {"complaints": complaints, "total": len(complaints)}

@app.get("/api/complaints/{complaint_id}")
def get_complaint(complaint_id: str):
    complaint = get_complaint_by_id(complaint_id)
    if not complaint:
        raise HTTPException(status_code=404, detail="तक्रार सापडली नाही")
    return {"complaint": complaint}

@app.put("/api/complaints/{complaint_id}/status")
def update_complaint_status(complaint_id: str, req: StatusUpdateRequest):
    updated = update_complaint_record(complaint_id, req.status, req.admin_remarks)
    if not updated:
        raise HTTPException(status_code=404, detail="तक्रार सापडली नाही किंवा अपडेट करता आली नाही")
        
    return {
        "success": True,
        "message": f"तक्रार स्थिती यशस्वीरित्या '{req.status}' अशी अपडेट करण्यात आली!",
        "complaint": updated
    }

# ----------------- Dashboard Statistics -----------------
@app.get("/api/stats")
def get_stats():
    return get_stats_summary()

# ----------------- Dada's Works & Dynamic Master Data Routes -----------------
@app.get("/api/dada-works")
def get_dada_works(include_inactive: bool = Query(False)):
    works = list_dynamic_collection("works", "sort_order")
    if not include_inactive:
        works = [w for w in works if w.get("is_active", True)]
    cfg = get_portal_config()
    return {
        "works": works,
        "leader": {
            "name": cfg.get("leader_name", "मा. श्री. वैभव (दादा) पाटील"),
            "title": cfg.get("leader_title", ""),
            "party": cfg.get("leader_party", ""),
            "logo": cfg.get("leader_logo_base64", ""),
            "tagline": cfg.get("leader_quote", ""),
            "office_address": cfg.get("leader_office", ""),
            "helpline": cfg.get("helpline_display", ""),
        }
    }

@app.get("/api/admin/tasks")
def get_admin_tasks():
    return {"tasks": list_dynamic_collection("admin_tasks", "created_at", descending=True)}

@app.post("/api/admin/tasks")
def save_admin_task(req: DynamicItemRequest):
    now_str = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    tid = req.id.strip() if req.id else f"TASK-{int(datetime.datetime.now().timestamp()) % 100000}"
    payload = dict(req.data)
    payload["id"] = tid
    payload.setdefault("created_at", now_str)
    payload["updated_at"] = now_str
    saved = upsert_dynamic_doc("admin_tasks", tid, payload)
    return {"success": True, "task": saved}

@app.delete("/api/admin/tasks/{task_id}")
def remove_admin_task(task_id: str):
    return {"success": delete_dynamic_doc("admin_tasks", task_id)}

@app.get("/api/admin/users")
def get_admin_users():
    return {"users": list_all_users()}

@app.post("/api/admin/works")
def save_admin_work(req: DynamicItemRequest):
    wid = req.id.strip() if req.id else f"work_{int(datetime.datetime.now().timestamp())}"
    payload = dict(req.data)
    payload["id"] = wid
    payload.setdefault("created_at", datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S"))
    return {"success": True, "work": upsert_dynamic_doc("works", wid, payload)}

@app.delete("/api/admin/works/{work_id}")
def remove_admin_work(work_id: str):
    return {"success": delete_dynamic_doc("works", work_id)}

@app.post("/api/admin/categories")
def save_admin_category(req: DynamicItemRequest):
    cid = req.id.strip() if req.id else f"cat_{int(datetime.datetime.now().timestamp())}"
    return {"success": True, "category": upsert_dynamic_doc("categories", cid, req.data)}

@app.delete("/api/admin/categories/{cat_id}")
def remove_admin_category(cat_id: str):
    return {"success": delete_dynamic_doc("categories", cat_id)}

@app.post("/api/admin/wards")
def save_admin_ward(req: DynamicItemRequest):
    wid = req.id.strip() if req.id else f"ward_{int(datetime.datetime.now().timestamp())}"
    return {"success": True, "ward": upsert_dynamic_doc("wards", wid, req.data)}

@app.delete("/api/admin/wards/{ward_id}")
def remove_admin_ward(ward_id: str):
    return {"success": delete_dynamic_doc("wards", ward_id)}

@app.post("/api/admin/config")
def update_admin_config(req: DynamicItemRequest):
    return {"success": True, "config": save_portal_config(req.data)}

# ----------------- SMTP Logs & Outbox -----------------
@app.get("/api/smtp-logs")
def get_smtp_logs():
    logs = fetch_recent_smtp_logs(50)
    return {"logs": logs}

@app.post("/api/complaints/{complaint_id}/resend-email")
def resend_complaint_email(complaint_id: str):
    complaint = get_complaint_by_id(complaint_id)
    if not complaint:
        raise HTTPException(status_code=404, detail="तक्रार सापडली नाही")
    result = send_complaint_email(complaint)
    return {
        "success": "DELIVERED" in result["status"],
        "delivery": result
    }

# ----------------- Static SPA Frontend Fallback -----------------
@app.get("/{full_path:path}")
def serve_spa(full_path: str):
    if full_path.startswith("api/") or full_path.startswith("assets/") or full_path.startswith("uploads/"):
        raise HTTPException(status_code=404)
        
    index_file = os.path.join(FRONTEND_DIST, "index.html")
    if os.path.exists(index_file):
        return FileResponse(index_file)
        
    return HTMLResponse(
        """
        <html>
        <head><title>आपला दादा पोर्टल</title><meta charset='utf-8'></head>
        <body style='font-family:sans-serif; text-align:center; padding:50px;'>
            <h2>आपला दादा नागरी तक्रार निवारण कक्ष - विटा खानापूर</h2>
            <p>पोर्टल लोड होत आहे...</p>
        </body>
        </html>
        """
    )
