import os
import sys
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE

# Initialize Widescreen 16:9 Presentation
prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
blank_layout = prs.slide_layouts[6]

# Define Premium Color Palette
NAVY_BG = RGBColor(11, 19, 43)        # #0B132B Dark Navy
NAVY_CARD = RGBColor(19, 32, 60)      # #13203C Deep Blue Card
SAFFRON = RGBColor(234, 88, 12)       # #EA580C Saffron Orange (Dada Theme)
GOLD = RGBColor(245, 158, 11)         # #F59E0B Warm Gold
WHITE = RGBColor(255, 255, 255)       # Pure White
LIGHT_SLATE = RGBColor(241, 245, 249) # #F1F5F9 Soft Light Background
CARD_BG = RGBColor(255, 255, 255)     # White card
BORDER_COLOR = RGBColor(226, 232, 240)# Slate Border
TEXT_DARK = RGBColor(15, 23, 42)      # Deep Slate #0F172A
TEXT_MUTED = RGBColor(100, 116, 139)  # Slate Muted #64748B
GREEN = RGBColor(16, 185, 129)        # Emerald #10B981

FONT_FAMILY = "Segoe UI"

def set_slide_background(slide, color):
    bg_shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, Inches(13.333), Inches(7.5))
    bg_shape.fill.solid()
    bg_shape.fill.fore_color.rgb = color
    bg_shape.line.fill.background()
    return bg_shape

def add_header(slide, title, category, is_dark=False):
    # Top banner stripe
    stripe = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.8), Inches(0.4), Inches(11.733), Inches(0.06))
    stripe.fill.solid()
    stripe.fill.fore_color.rgb = SAFFRON
    stripe.line.fill.background()

    # Category Pill
    pill = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(0.55), Inches(3.2), Inches(0.35))
    pill.fill.solid()
    pill.fill.fore_color.rgb = SAFFRON if is_dark else RGBColor(255, 241, 230)
    pill.line.fill.background()
    tf_p = pill.text_frame
    tf_p.word_wrap = True
    p_p = tf_p.paragraphs[0]
    p_p.text = category
    p_p.font.size = Pt(10)
    p_p.font.bold = True
    p_p.font.name = FONT_FAMILY
    p_p.font.color.rgb = WHITE if is_dark else SAFFRON
    p_p.alignment = PP_ALIGN.CENTER

    # Main Title
    tb = slide.shapes.add_textbox(Inches(0.75), Inches(0.95), Inches(11.8), Inches(0.65))
    tf = tb.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title
    p.font.size = Pt(22)
    p.font.bold = True
    p.font.name = FONT_FAMILY
    p.font.color.rgb = WHITE if is_dark else TEXT_DARK

def add_card(slide, left, top, width, height, bg_color=CARD_BG, border_color=BORDER_COLOR):
    card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    card.fill.solid()
    card.fill.fore_color.rgb = bg_color
    if border_color:
        card.line.color.rgb = border_color
        card.line.width = Pt(1.2)
    else:
        card.line.fill.background()
    return card

# ==============================================================================
# SLIDE 1: Title Slide (भव्य मुखपृष्ठ)
# ==============================================================================
slide1 = prs.slides.add_slide(blank_layout)
set_slide_background(slide1, NAVY_BG)

# Decorative saffron accent panel
acc = slide1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(0.4), Inches(7.5))
acc.fill.solid()
acc.fill.fore_color.rgb = SAFFRON
acc.line.fill.background()

# Logo
logo_path = os.path.join("assets", "screenshots", "logo.png")
if os.path.exists(logo_path):
    slide1.shapes.add_picture(logo_path, Inches(1.2), Inches(1.0), width=Inches(1.8))

# Title & Subtitle Box
tb1 = slide1.shapes.add_textbox(Inches(3.3), Inches(0.95), Inches(9.2), Inches(3.2))
tf1 = tb1.text_frame
tf1.word_wrap = True

p1 = tf1.paragraphs[0]
p1.text = "विटा-खानापूर विधानसभा मतदारसंघ • विजय संकल्प २०२६"
p1.font.size = Pt(14)
p1.font.bold = True
p1.font.color.rgb = GOLD
p1.font.name = FONT_FAMILY

p2 = tf1.add_paragraph()
p2.text = "आपला दादा महापोर्टल"
p2.font.size = Pt(36)
p2.font.bold = True
p2.font.color.rgb = WHITE
p2.font.name = FONT_FAMILY

p3 = tf1.add_paragraph()
p3.text = "नागरी तक्रार निवारण कक्ष, विकासकामे डेटाबेस व एआय-सक्षम सुशासन"
p3.font.size = Pt(17)
p3.font.color.rgb = RGBColor(226, 232, 240)
p3.font.name = FONT_FAMILY

# Key Value Pillars Cards
cols_data = [
    ("१. प्रत्यक्ष कामाचा पुरावा", "५,०००+ सोडवलेल्या तक्रारींचा डिजिटल पुरावा मतदारांसमोर ठेवून विरोधकांचे आरोप निष्प्रभ करणे."),
    ("२. २४x७ थेट जनसंपर्क", "अबालवृद्धांसाठी अस्सल मराठीत सुलभ पोर्टल, इन्स्टंट ईमेल व व्हॉट्सॲप अलर्ट्स."),
    ("३. भविष्यातील AI वॉर रूम", "मराठी व्हॉईस असिस्टंट, वॉर्डनिहाय असंतोष मॅपिंग व विजयाचा अचूक स्ट्रॅटेजिक डाटा.")
]

for i, (head, desc) in enumerate(cols_data):
    cx = Inches(1.2 + i * 3.75)
    c_card = add_card(slide1, cx, Inches(4.3), Inches(3.5), Inches(2.3), bg_color=NAVY_CARD, border_color=SAFFRON)
    tb_c = slide1.shapes.add_textbox(cx + Inches(0.15), Inches(4.45), Inches(3.2), Inches(2.0))
    tf_c = tb_c.text_frame
    tf_c.word_wrap = True
    
    ph = tf_c.paragraphs[0]
    ph.text = head
    ph.font.size = Pt(14)
    ph.font.bold = True
    ph.font.color.rgb = GOLD
    ph.font.name = FONT_FAMILY
    
    pd = tf_c.add_paragraph()
    pd.text = desc
    pd.font.size = Pt(11)
    pd.font.color.rgb = RGBColor(203, 213, 225)
    pd.font.name = FONT_FAMILY

# Footer attribution
tb_foot = slide1.shapes.add_textbox(Inches(1.2), Inches(6.8), Inches(11.0), Inches(0.4))
tf_foot = tb_foot.text_frame
p_foot = tf_foot.paragraphs[0]
p_foot.text = "लोकनेते मा. श्री. वैभव (दादा) पाटील जनसंपर्क कार्यालय • शिवाजी चौक, विटा-खानापूर"
p_foot.font.size = Pt(10)
p_foot.font.color.rgb = TEXT_MUTED
p_foot.font.name = FONT_FAMILY

# ==============================================================================
# SLIDE 2: Political Vision (निवडणूक विजयाचे धोरणात्मक उद्दिष्ट)
# ==============================================================================
slide2 = prs.slides.add_slide(blank_layout)
set_slide_background(slide2, LIGHT_SLATE)
add_header(slide2, "प्रकल्पाचे ध्येय: पारदर्शक कारभारातून विधानसभा निवडणूक विजय संकल्प", "धोरणात्मक राजकीय उद्दिष्ट (POLITICAL STRATEGY)")

# Left Box: Core Problem & Solution
c_left = add_card(slide2, Inches(0.8), Inches(1.8), Inches(5.6), Inches(5.1), bg_color=WHITE, border_color=BORDER_COLOR)
tb_l = slide2.shapes.add_textbox(Inches(1.0), Inches(1.95), Inches(5.2), Inches(4.7))
tf_l = tb_l.text_frame
tf_l.word_wrap = True

p = tf_l.paragraphs[0]
p.text = "पारंपारिक राजकारण विरूद्ध 'आपला दादा' डिजिटल सुशासन"
p.font.size = Pt(15)
p.font.bold = True
p.font.color.rgb = SAFFRON

bullets_left = [
    ("केवळ तोंडी आश्वासने संपली:", "विरोधक केवळ भाषणात विकास दाखवतात; दादांनी प्रत्येक गल्लीतील कामाचा डिजिटल पुरावा जनतेसमोर ठेवला आहे."),
    ("प्रत्येक मतदाराशी थेट नाळ:", "तक्रार दाखल झाल्यापासून ती जागेवर 'निकाली काढली' जाईपर्यंत नागरिकाला थेट दादांच्या कार्यालयातून माहिती मिळते."),
    ("एंटी-इन्कम्बन्सीचा खात्मा:", "गावोगावी फिरताना 'माझे हे काम झाले नाही' म्हणणाऱ्या मतदाराला जागेवर त्याचा तक्रार टोकन आयडी व कामाचा स्टेटस दाखवता येतो."),
    ("तरुणाई व कुटुंबांचा विश्वास:", "अद्ययावत तंत्रज्ञान आणि मोबाईल ॲप इंटरफेसमुळे नवीन तरुण मतदार आणि महिला वर्ग दादांच्या पाठीशी ठामपणे उभा राहतो.")
]
for title_b, desc_b in bullets_left:
    pb = tf_l.add_paragraph()
    pb.text = f"• {title_b} "
    pb.font.bold = True
    pb.font.size = Pt(11)
    pb.font.color.rgb = TEXT_DARK
    
    # Description
    pbd = tf_l.add_paragraph()
    pbd.text = f"   {desc_b}"
    pbd.font.size = Pt(10.5)
    pbd.font.color.rgb = TEXT_MUTED

# Right Box: Strategic Election War Room Pillars
c_right = add_card(slide2, Inches(6.8), Inches(1.8), Inches(5.7), Inches(5.1), bg_color=WHITE, border_color=BORDER_COLOR)
tb_r = slide2.shapes.add_textbox(Inches(7.0), Inches(1.95), Inches(5.3), Inches(4.7))
tf_r = tb_r.text_frame
tf_r.word_wrap = True

p_r = tf_r.paragraphs[0]
p_r.text = "निवडणूक विजयाचे ४ डिजिटल आधारस्तंभ (Election Pillars)"
p_r.font.size = Pt(15)
p_r.font.bold = True
p_r.font.color.rgb = NAVY_BG

right_pillars = [
    ("१. वॉर्डनिहाय अचूक रिपोर्ट कार्ड", "विटा शहर व खानापूर तालुक्यातील प्रत्येक प्रभागात किती रस्ते, गटारी, पाणी योजना केल्या याचा छापील व डिजिटल अहवाल तयार होतो."),
    ("२. मतदारांचे थेट व्हॉट्सॲप / ईमेल मॅपिंग", "हजारो नागरिकांचे मोबाईल नंबर्स, गावे आणि प्रभाग कायदेशीररीत्या संकलित होऊन प्रचार काळात अचूक संदेश पोहोचवता येतात."),
    ("३. जलद निवारण यंत्रणा (SLA Guarantee)", "तक्रार येताच संबंधित कार्यकर्त्याला किंवा विभागाला तत्काळ सूचना देऊन २४ ते ७२ तासांत समस्या सोडवली जाते."),
    ("४. 'दादा, आमचे हक्काचे नेते' ही भावनिक प्रतिमा", "संकटात धावून येणारा, खिशातील मोबाईलवर उपलब्ध असणारा लोकनेता अशी दादांची प्रतिमा जनतेच्या मनावर कायमची ठसते.")
]
for head_p, body_p in right_pillars:
    ph = tf_r.add_paragraph()
    ph.text = f"✔ {head_p}"
    ph.font.bold = True
    ph.font.size = Pt(11)
    ph.font.color.rgb = GREEN
    
    pbd = tf_r.add_paragraph()
    pbd.text = f"   {body_p}"
    pbd.font.size = Pt(10.5)
    pbd.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 3: Ground Proof & Leadership (दादांची प्रत्यक्ष विकासकामे)
# ==============================================================================
slide3 = prs.slides.add_slide(blank_layout)
set_slide_background(slide3, LIGHT_SLATE)
add_header(slide3, "जनतेच्या सेवेतील अविरत कर्तृत्व: प्रत्यक्ष विकासकामे व ऐतिहासिक सन्मान", "थेट जमिनीवरील कामगिरीचा पुरावा (GROUND EVIDENCE)")

works_data = [
    ("dada_cleanliness.jpg", "स्वच्छ व सुंदर विटा अभियान", "प्रभागातील रस्त्यांची प्रत्यक्ष पाहणी, कचराकुंडी मुक्त परिसर मोहीम व स्वच्छता कर्मचाऱ्यांना आधुनिक साधनांचे वाटप."),
    ("dada_youth_aitrc.jpg", "युवा सक्षमीकरण व NSS शिबीर", "AITRC विटा येथे ग्रामीण तरुणांशी संवाद, राष्ट्रनिर्माणात युवकांचा वाटा व तांत्रिक शिक्षणासाठी भरीव पाठबळ."),
    ("dada_plantation.jpg", "भव्य श्रमदान व पर्यावरण संवर्धन", "महाविद्यालयीन स्वयंसेवकांसह ५००+ वृक्षारोपण मोहीम, जलसंधारण व विटा-खानापूर हरित पट्टा निर्मिती."),
    ("dada_president_award.jpg", "मा. राष्ट्रपतींच्या हस्ते राष्ट्रीय गौरव", "नवी दिल्ली येथे तत्कालीन महामहीम राष्ट्रपती रामनाथ कोविंद यांच्या हस्ते विशेष राष्ट्रीय पुरस्कार स्वीकारताना दादा.")
]

for idx, (img_name, w_title, w_desc) in enumerate(works_data):
    wx = Inches(0.8 + idx * 2.95)
    card_w = add_card(slide3, wx, Inches(1.8), Inches(2.8), Inches(5.1), bg_color=WHITE, border_color=BORDER_COLOR)
    
    # Image
    img_path = os.path.join("assets", "screenshots", img_name)
    if os.path.exists(img_path):
        slide3.shapes.add_picture(img_path, wx + Inches(0.12), Inches(1.92), width=Inches(2.56), height=Inches(1.8))
        
    tb_w = slide3.shapes.add_textbox(wx + Inches(0.12), Inches(3.85), Inches(2.56), Inches(2.9))
    tf_w = tb_w.text_frame
    tf_w.word_wrap = True
    
    pt = tf_w.paragraphs[0]
    pt.text = w_title
    pt.font.size = Pt(12)
    pt.font.bold = True
    pt.font.color.rgb = SAFFRON
    
    pd = tf_w.add_paragraph()
    pd.text = w_desc
    pd.font.size = Pt(9.5)
    pd.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 4: Portal Features & Application Flow (पोर्टलची कार्यप्रणाली)
# ==============================================================================
slide4 = prs.slides.add_slide(blank_layout)
set_slide_background(slide4, LIGHT_SLATE)
add_header(slide4, "नागरिकांच्या तक्रारीपासून थेट निकालापर्यंत: ५ टप्प्यांची कार्यप्रणाली", "पोर्टल कार्यप्रवाह (APPLICATION FLOW)")

# Flowchart steps cards
steps = [
    ("पायरी १", "सुलभ नोंदणी / लॉगिन", "नागरिक फक्त नाव किंवा मोबाईल नंबरने ओटीपी किंवा पासवर्डद्वारे सुरक्षित लॉगिन करतो."),
    ("पायरी २", "तक्रार दाखल व फोटो", "रस्ते, पाणी, वीज किंवा योजना निवडून प्रत्यक्ष जागेचा फोटो व वर्णनासह तक्रार नोंदवणे."),
    ("पायरी ३", "टोकन व इन्स्टंट ईमेल", "AD-2026-XXXX युनिक टोकन जनरेट होऊन दादांच्या कार्यालयास अधिकृत ईमेल त्वरित पाठवला जातो."),
    ("पायरी ४", "प्रत्यक्ष पाहणी व काम", "दादांचे प्रतिनिधी जागेवर जाऊन संबंधित विभागामार्फत रस्त्याचे किंवा समस्येचे काम पूर्ण करतात."),
    ("पायरी ५", "निकाली (Done) व अहवाल", "ॲडमिन स्टेटस 'निकाली काढली' करतो; नागरिकाच्या डॅशबोर्डवर थेट हिरवा बॅज व शेरा अपडेट होतो!")
]

for s_i, (step_num, step_title, step_desc) in enumerate(steps):
    sx = Inches(0.8 + s_i * 2.38)
    scard = add_card(slide4, sx, Inches(1.8), Inches(2.25), Inches(2.3), bg_color=WHITE, border_color=BORDER_COLOR)
    
    tb_s = slide4.shapes.add_textbox(sx + Inches(0.1), Inches(1.9), Inches(2.05), Inches(2.1))
    tf_s = tb_s.text_frame
    tf_s.word_wrap = True
    
    p1 = tf_s.paragraphs[0]
    p1.text = step_num
    p1.font.size = Pt(10)
    p1.font.bold = True
    p1.font.color.rgb = SAFFRON
    
    p2 = tf_s.add_paragraph()
    p2.text = step_title
    p2.font.size = Pt(11.5)
    p2.font.bold = True
    p2.font.color.rgb = NAVY_BG
    
    p3 = tf_s.add_paragraph()
    p3.text = step_desc
    p3.font.size = Pt(9)
    p3.font.color.rgb = TEXT_MUTED

# Embedded Screenshots Row
screenshots_ui = [
    ("citizen_login_ui.png", "नागरिक लॉगिन व नोंदणी इंटरफेस", Inches(0.8), Inches(4.3), Inches(3.6)),
    ("admin_login_ui.png", "प्रशासकीय कक्ष सुरक्षित लॉगिन", Inches(4.8), Inches(4.3), Inches(3.6)),
    ("email_logs_outbox.png", "थेट ईमेल आउटबॉक्स व तक्रार ट्रॅकिंग", Inches(8.8), Inches(4.3), Inches(3.7))
]

for s_img, s_label, sx_img, sy_img, sw_img in screenshots_ui:
    img_full = os.path.join("assets", "screenshots", s_img)
    if os.path.exists(img_full):
        slide4.shapes.add_picture(img_full, sx_img, sy_img, width=sw_img, height=Inches(2.15))
        
    tb_lbl = slide4.shapes.add_textbox(sx_img, sy_img + Inches(2.2), sw_img, Inches(0.35))
    tf_lbl = tb_lbl.text_frame
    p_lbl = tf_lbl.paragraphs[0]
    p_lbl.text = s_label
    p_lbl.font.size = Pt(9.5)
    p_lbl.font.bold = True
    p_lbl.font.color.rgb = TEXT_MUTED
    p_lbl.alignment = PP_ALIGN.CENTER

# ==============================================================================
# SLIDE 5: Current Tech Stack & Cloud Infrastructure (क्लाऊड तंत्रज्ञान)
# ==============================================================================
slide5 = prs.slides.add_slide(blank_layout)
set_slide_background(slide5, LIGHT_SLATE)
add_header(slide5, "आधुनिक व सुरक्षित तांत्रिक पाया: शून्य खर्च व १००% क्लाऊड सुरक्षा", "सद्यस्थितीतील तंत्रज्ञान (CURRENT TECH STACK)")

# Left column: Architecture components
tech_stack = [
    ("Google Firebase Cloud Firestore", "डेटाबेस कधीही नष्ट होत नाही; Render सर्व्हर स्लीप मोडमध्ये गेला तरी नागरिकांची खाती, तक्रारी व ईमेल लॉग्स क्लाऊडवर १००% कायमस्वरूपी सुरक्षित (Spark Free Plan - Lifetime $0)."),
    ("Python FastAPI & Uvicorn ASGI", "हाय-स्पीड, ॲसिंक्रोनस बॅकएंड; मिलिसेकंदात शेकडो विनंत्या हाताळण्याची क्षमता. Pydantic डेटा व्हॅलिडेशनमुळे एकही चुकीची नोंद डेटाबेसमध्ये जात नाही."),
    ("Advanced React & Tailwind CSS", "मोबाईल ॲप सारखा 'नो-झूम' (App-level interface) अनुभव; लॅपटॉपवर विस्तीर्ण १७०० पिक्सेल वाईडस्क्रीन डॅशबोर्ड. कसलेही अनपेक्षित इमोजी नसलेले अधिकृत SVG आयकॉन्स."),
    ("Resend HTTPS Email Engine (Port 443)", "Render च्या मोफत सर्व्हरवरील SMTP पोर्ट ५८७ ब्लॉकवर मात करून थेट सुरक्षित HTTPS पोर्टवरून 'sagareparth@gmail.com' वर अधिकृत मराठी तक्रार पत्र त्वरित पाठवणे.")
]

for t_i, (t_title, t_desc) in enumerate(tech_stack):
    ty = Inches(1.8 + t_i * 1.28)
    t_card = add_card(slide5, Inches(0.8), ty, Inches(6.8), Inches(1.18), bg_color=WHITE, border_color=BORDER_COLOR)
    
    tb_t = slide5.shapes.add_textbox(Inches(1.0), ty + Inches(0.08), Inches(6.4), Inches(1.0))
    tf_t = tb_t.text_frame
    tf_t.word_wrap = True
    
    p1 = tf_t.paragraphs[0]
    p1.text = f"⚙ {t_title}"
    p1.font.size = Pt(12)
    p1.font.bold = True
    p1.font.color.rgb = SAFFRON
    
    p2 = tf_t.add_paragraph()
    p2.text = t_desc
    p2.font.size = Pt(9.5)
    p2.font.color.rgb = TEXT_MUTED

# Right Column: Firebase Firestore Evidence
c_fb = add_card(slide5, Inches(8.0), Inches(1.8), Inches(4.5), Inches(5.1), bg_color=WHITE, border_color=BORDER_COLOR)
tb_fb_t = slide5.shapes.add_textbox(Inches(8.2), Inches(1.95), Inches(4.1), Inches(0.5))
tf_fb_t = tb_fb_t.text_frame
p_fb_h = tf_fb_t.paragraphs[0]
p_fb_h.text = "Google Firebase Cloud Firestore थेट पुरावा"
p_fb_h.font.size = Pt(13)
p_fb_h.font.bold = True
p_fb_h.font.color.rgb = NAVY_BG

fb_img = os.path.join("assets", "screenshots", "firebase_firestore.png")
if os.path.exists(fb_img):
    slide5.shapes.add_picture(fb_img, Inches(8.2), Inches(2.45), width=Inches(4.1), height=Inches(3.2))

tb_fb_d = slide5.shapes.add_textbox(Inches(8.2), Inches(5.8), Inches(4.1), Inches(0.9))
tf_fb_d = tb_fb_d.text_frame
tf_fb_d.word_wrap = True
p_fb_d = tf_fb_d.paragraphs[0]
p_fb_d.text = "आपला दादा (aaple-dada) प्रकल्पाचा अधिकृत क्लाऊड डेटाबेस सक्रिय असून दररोज ५०,००० वाचन व २०,००० लेखन पूर्णपणे मोफत उपलब्ध आहे."
p_fb_d.font.size = Pt(9.5)
p_fb_d.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 6: Enterprise Scaling Architecture (आयटी इंडस्ट्री मानकांनुसार स्केलिंग)
# ==============================================================================
slide6 = prs.slides.add_slide(blank_layout)
set_slide_background(slide6, LIGHT_SLATE)
add_header(slide6, "निवडणूक काळात १,००,०००+ नागरिकांचा ताण हाताळण्यासाठी स्केलेबिलिटी आराखडा", "आयटी मानकांनुसार महा-विस्तार (ENTERPRISE SCALING)")

scale_tiers = [
    ("१. Cloudflare CDN Layer (स्पीड & संरक्षण)", "विटा-खानापूरमधील मतदारांच्या जवळच्या सर्व्हरवरून पोर्टल ५० मिलीसेकंदात उघडणे. DDoS हल्ले आणि बॉट्सपासून पोर्टल १००% सुरक्षित ठेवणे."),
    ("२. Docker & Kubernetes Auto-Scaling", "निवडणुकीच्या दिवशी मतदारांची गर्दी १० पटीने वाढली तरी ट्रॅफिकनुसार आपोआप कंटेनर्स वाढवणे (Zero Downtime)."),
    ("३. Redis In-Memory Cache (अतिजलद वाचन)", "दादांची विकासकामे, आकडेवारी आणि वॉर्डनिहाय याद्या मेमरीमध्ये कॅश करून मुख्य डेटाबेसवरचा ९०% लोड कमी करणे."),
    ("४. Celery & RabbitMQ Message Queues", "एकाच मिनिटात ५,००० तक्रारी आल्या तरी ईमेल व व्हॉट्सॲप मेसेज बॅकग्राउंड रांगेत (Queues) ठेवून विनाविलंब पाठवणे."),
    ("५. Enterprise DB Sharding & Multi-Region", "Firebase Enterprise किंवा Managed PostgreSQL क्लस्टरसह डेटाचे भौगोलिक बॅकअप व अखंड उपलब्धता सुनिश्चित करणे.")
]

for s_idx, (st_name, st_body) in enumerate(scale_tiers):
    sy = Inches(1.8 + s_idx * 1.02)
    sc = add_card(slide6, Inches(0.8), sy, Inches(11.733), Inches(0.92), bg_color=WHITE, border_color=BORDER_COLOR)
    
    tb_sc = slide6.shapes.add_textbox(Inches(1.0), sy + Inches(0.06), Inches(11.3), Inches(0.8))
    tf_sc = tb_sc.text_frame
    tf_sc.word_wrap = True
    
    p1 = tf_sc.paragraphs[0]
    p1.text = st_name
    p1.font.size = Pt(12)
    p1.font.bold = True
    p1.font.color.rgb = SAFFRON
    
    p2 = tf_sc.add_paragraph()
    p2.text = st_body
    p2.font.size = Pt(10)
    p2.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 7: Future AI Integration (भविष्यातील दादा AI क्रांती)
# ==============================================================================
slide7 = prs.slides.add_slide(blank_layout)
set_slide_background(slide7, NAVY_BG)
add_header(slide7, "भविष्यातील तंत्रज्ञान: 'दादा AI' व्हॉईस असिस्टंट व प्रेडिक्टिव्ह वॉर रूम", "कृत्रिम बुद्धिमत्ता क्रांती (FUTURE AI INTEGRATION)", is_dark=True)

ai_features = [
    ("🎙️ दादा AI मराठी व्हॉईस असिस्टंट", "ग्रामीण भागातील अशिक्षित किंवा वयोवृद्ध नागरिकांना टाईप करता येत नाही. ते फक्त मोबाईलमधील माईकवर बोलतील: 'दादा, आमच्या विहिरीचे पाणी दूषित झाले आहे.' AI त्यांचा आवाज मराठीत टाईप करून आपोआप तक्रार दाखल करेल!"),
    ("🧠 AI Auto-Categorization & Routing", "तक्रारीचा मजकूर समजून AI आपोआप ओळखेल की हा रस्ता, पाणीपुरवठा, महावितरण की शासकीय योजनेचा प्रश्न आहे आणि संबंधित कर्मचाऱ्याला त्वरित थेट फॉरवर्ड करेल."),
    ("📲 WhatsApp AI चॅटबॉट एकत्रीकरण", "नागरिक कोणत्याही ॲप डाऊनलोडशिवाय थेट दादांच्या अधिकृत व्हॉट्सॲप नंबरवर फोटो किंवा व्हॉईस नोट पाठवून १ सेकंदात टोकन मिळवू शकतील."),
    ("📊 AI व्होटर सेंटिमेंट व वॉर्ड हिटमॅप", "मतदानाच्या आधी कोणत्या वॉर्डात नागरिकांमध्ये पाण्याची किंवा रस्त्यांची तीव्र नाराजी आहे, हे AI नकाशावर दाखवेल. दादांची टीम मतदानाच्या १५ दिवस आधी तिथे जाऊन समस्या सोडवेल व मते सुरक्षित करेल!")
]

for a_idx, (a_title, a_desc) in enumerate(ai_features):
    col = a_idx % 2
    row = a_idx // 2
    ax = Inches(0.8 + col * 5.95)
    ay = Inches(1.8 + row * 2.5)
    
    add_card(slide7, ax, ay, Inches(5.75), Inches(2.3), bg_color=NAVY_CARD, border_color=SAFFRON)
    
    tb_a = slide7.shapes.add_textbox(ax + Inches(0.2), ay + Inches(0.15), Inches(5.35), Inches(2.0))
    tf_a = tb_a.text_frame
    tf_a.word_wrap = True
    
    p1 = tf_a.paragraphs[0]
    p1.text = a_title
    p1.font.size = Pt(13.5)
    p1.font.bold = True
    p1.font.color.rgb = GOLD
    p1.font.name = FONT_FAMILY
    
    p2 = tf_a.add_paragraph()
    p2.text = a_desc
    p2.font.size = Pt(10)
    p2.font.color.rgb = RGBColor(226, 232, 240)
    p2.font.name = FONT_FAMILY

# ==============================================================================
# SLIDE 8: Universal User-Friendliness (अबालवृद्धांसाठी अत्यंत सोपा इंटरफेस)
# ==============================================================================
slide8 = prs.slides.add_slide(blank_layout)
set_slide_background(slide8, LIGHT_SLATE)
add_header(slide8, "लहान मुलांपासून ज्येष्ठ नागरिकांपर्यंत: प्रत्येकासाठी अत्यंत सोपा संवाद", "सर्वसमावेशक जनसंवाद (USER-FRIENDLY ACCESSIBILITY)")

demographics = [
    ("👦 शाळकरी मुले व विद्यार्थी", "शाळा-महाविद्यालयांच्या परिसरातील रस्ते, खेळाची मैदाने, वाचनालये व तांत्रिक शिक्षणासाठी हक्काचे व्यासपीठ."),
    ("👨‍🎓 तरुण मतदार व सुशिक्षित वर्ग", "रोजगार मार्गदर्शन, शासकीय योजना, स्पर्धा परीक्षा सहकार्य व आधुनिक डिजिटल कारभारावर ठाम विश्वास."),
    ("👩 माता-भगिनी व महिला मंडळे", "पिण्याचे पाणी, परिसरातील पथदिवे, सुरक्षित रस्ते व महिला बचत गट योजनांचे त्वरित निराकरण."),
    ("👴 आजी-आजोबा व ज्येष्ठ नागरिक", "कोणताही किचकट पासवर्ड नाही; फक्त नाव किंवा मोबाईल नंबरने तक्रार. पेन्शन व आरोग्य समस्यांवर तातडीने दादांचा मदतीचा हात.")
]

for d_i, (d_group, d_detail) in enumerate(demographics):
    dx = Inches(0.8 + d_i * 2.95)
    add_card(slide8, dx, Inches(1.8), Inches(2.8), Inches(5.1), bg_color=WHITE, border_color=BORDER_COLOR)
    
    tb_d = slide8.shapes.add_textbox(dx + Inches(0.15), Inches(2.0), Inches(2.5), Inches(4.7))
    tf_d = tb_d.text_frame
    tf_d.word_wrap = True
    
    p1 = tf_d.paragraphs[0]
    p1.text = d_group
    p1.font.size = Pt(13)
    p1.font.bold = True
    p1.font.color.rgb = SAFFRON
    
    p2 = tf_d.add_paragraph()
    p2.text = d_detail
    p2.font.size = Pt(11)
    p2.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 9: War Room & Campaign Impact (निवडणूक प्रचारातील अमोघ शस्त्र)
# ==============================================================================
slide9 = prs.slides.add_slide(blank_layout)
set_slide_background(slide9, LIGHT_SLATE)
add_header(slide9, "निवडणूक प्रचारातील अमोघ शस्त्र: प्रत्यक्ष आकडेवारी व मतदारांचा विश्वास", "इलेक्शन वॉर रूम ताकद (WAR ROOM ADVANTAGE)")

campaign_pillars = [
    ("१. जाहीर सभांमध्ये डिजिटल स्क्रीनवर थेट पुरावे", "दादांच्या प्रत्येक जाहीर सभेत विरोधकांच्या खोट्या आरोपांना उत्तर देण्यासाठी मोठ्या एलईडी स्क्रीनवर थेट वॉर्डनिहाय कामांचा डॅशबोर्ड दाखवता येईल."),
    ("२. वॉर्डनिहाय मुद्रित रिपोर्ट कार्ड वाटप", "प्रचार कार्यकर्ते मतदारांच्या घरी जाताना छापील अहवाल घेऊन जातील: 'दादांनी तुमच्या सोनार गल्लीत ८६ तक्रारी २४ तासांत सोडवल्या, हे पाहा टोकन नंबर्स!'"),
    ("३. मतदानाच्या आदल्या दिवशी वैयक्तिक संपर्क", "ज्या हजारो नागरिकांची कामे झाली आहेत, त्यांना वैयक्तिक कृतज्ञता मेसेज: 'आपली समस्या सोडवण्याचे भाग्य लाभले, आता आपला आशीर्वाद दादांना द्या.'"),
    ("४. 'कामाचा माणूस' ही अढळ राजकीय प्रतिमा", "महाराष्ट्रातील एकाही आमदाराकडे किंवा नेत्याकडे एवढी पारदर्शक तक्रार निवारण सिस्टिम नाही. दादांचा हा उपक्रम संपूर्ण राज्यात आदर्श ठरेल.")
]

for c_i, (c_head, c_body) in enumerate(campaign_pillars):
    cy = Inches(1.8 + c_i * 1.28)
    add_card(slide9, Inches(0.8), cy, Inches(11.733), Inches(1.15), bg_color=WHITE, border_color=BORDER_COLOR)
    
    tb_c = slide9.shapes.add_textbox(Inches(1.0), cy + Inches(0.08), Inches(11.3), Inches(1.0))
    tf_c = tb_c.text_frame
    tf_c.word_wrap = True
    
    p1 = tf_c.paragraphs[0]
    p1.text = c_head
    p1.font.size = Pt(13)
    p1.font.bold = True
    p1.font.color.rgb = NAVY_BG
    
    p2 = tf_c.add_paragraph()
    p2.text = c_body
    p2.font.size = Pt(10.5)
    p2.font.color.rgb = TEXT_MUTED

# ==============================================================================
# SLIDE 10: Conclusion & Next Steps (निष्कर्ष व विजय संकल्प)
# ==============================================================================
slide10 = prs.slides.add_slide(blank_layout)
set_slide_background(slide10, NAVY_BG)

# Central Accent Box
add_card(slide10, Inches(1.5), Inches(1.2), Inches(10.333), Inches(5.2), bg_color=NAVY_CARD, border_color=SAFFRON)

tb_end = slide10.shapes.add_textbox(Inches(1.8), Inches(1.5), Inches(9.7), Inches(4.6))
tf_end = tb_end.text_frame
tf_end.word_wrap = True

p_e1 = tf_end.paragraphs[0]
p_e1.text = "विटा-खानापूरचा शाश्वत विकास • लोकनेते वैभव दादांचा विजय निश्चित!"
p_e1.font.size = Pt(15)
p_e1.font.bold = True
p_e1.font.color.rgb = GOLD
p_e1.alignment = PP_ALIGN.CENTER

p_e2 = tf_end.add_paragraph()
p_e2.text = "आपला दादा, आपली ताकद!"
p_e2.font.size = Pt(36)
p_e2.font.bold = True
p_e2.font.color.rgb = WHITE
p_e2.alignment = PP_ALIGN.CENTER

p_e3 = tf_end.add_paragraph()
p_e3.text = "पुढील १० दिवसांचा तांत्रिक कृती आराखडा:"
p_e3.font.size = Pt(14)
p_e3.font.bold = True
p_e3.font.color.rgb = SAFFRON

roadmap_items = [
    "१. वॉर्डनिहाय ५० प्रमुख कार्यकर्त्यांना ॲडमिन पोर्टलचे थेट प्रशिक्षण देणे.",
    "२. विटा शहर व खानापूरमधील सर्व प्रमुख चौकांत 'आपला दादा' क्यूआर कोड व लिंकचे फलक लावणे.",
    "३. WhatsApp AI बॉट आणि मराठी व्हॉईस असिस्टंटची पहिली चाचणी पूर्ण करणे.",
    "४. विरोधी पक्षाच्या कोणत्याही आरोपाला उत्तर देण्यासाठी दररोज संध्याकाळी 'दैनिक तक्रार निकाल अहवाल' प्रसिद्ध करणे."
]
for item in roadmap_items:
    pi = tf_end.add_paragraph()
    pi.text = f"✔ {item}"
    pi.font.size = Pt(11)
    pi.font.color.rgb = RGBColor(226, 232, 240)

p_foot2 = tf_end.add_paragraph()
p_foot2.text = "\nलोकनेते मा. श्री. वैभव (दादा) पाटील जनसंपर्क कार्यालय • विटा, जि. सांगली"
p_foot2.font.size = Pt(11)
p_foot2.font.bold = True
p_foot2.font.color.rgb = GOLD
p_foot2.alignment = PP_ALIGN.CENTER

output_pptx = "Aapla_Dada_Election_Master_Presentation.pptx"
prs.save(output_pptx)
print(f"[SUCCESS] Presentation generated successfully: {output_pptx}")
