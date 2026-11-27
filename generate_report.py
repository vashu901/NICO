from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import inch, cm
from reportlab.platypus import (SimpleDocTemplate, Paragraph, Spacer, PageBreak,
                                 Table, TableStyle, HRFlowable, Image)
from reportlab.lib.enums import TA_CENTER, TA_LEFT, TA_JUSTIFY
from reportlab.platypus import KeepTogether
import os

OUTPUT = "docs/Project_Report.pdf"
os.makedirs("docs", exist_ok=True)

W, H = A4
NAVY   = colors.HexColor("#1a237e")
BLUE   = colors.HexColor("#1565c0")
LBLUE  = colors.HexColor("#e3f2fd")
GOLD   = colors.HexColor("#f9a825")
LGRAY  = colors.HexColor("#f5f5f5")
DGRAY  = colors.HexColor("#424242")
WHITE  = colors.white

styles = getSampleStyleSheet()

def S(name, **kw):
    return ParagraphStyle(name, **kw)

cover_title = S("CoverTitle", fontSize=26, textColor=WHITE, alignment=TA_CENTER,
                fontName="Helvetica-Bold", spaceAfter=10, leading=32)
cover_sub   = S("CoverSub",   fontSize=14, textColor=GOLD,  alignment=TA_CENTER,
                fontName="Helvetica-Bold", spaceAfter=6)
cover_body  = S("CoverBody",  fontSize=11, textColor=WHITE, alignment=TA_CENTER,
                fontName="Helvetica", spaceAfter=4, leading=16)

h1 = S("H1", fontSize=18, textColor=NAVY, fontName="Helvetica-Bold",
        spaceBefore=18, spaceAfter=8, borderPad=4)
h2 = S("H2", fontSize=13, textColor=BLUE, fontName="Helvetica-Bold",
        spaceBefore=12, spaceAfter=6)
body = S("Body", fontSize=10.5, textColor=DGRAY, fontName="Helvetica",
         spaceAfter=6, leading=16, alignment=TA_JUSTIFY)
bullet = S("Bullet", fontSize=10.5, textColor=DGRAY, fontName="Helvetica",
           spaceAfter=4, leading=15, leftIndent=18, bulletIndent=6)
toc_entry = S("TOC", fontSize=11, textColor=DGRAY, fontName="Helvetica",
              spaceAfter=5, leading=16)
toc_num   = S("TOCN", fontSize=11, textColor=NAVY, fontName="Helvetica-Bold",
              spaceAfter=5, leading=16)
center_bold = S("CB", fontSize=11, textColor=NAVY, fontName="Helvetica-Bold",
                alignment=TA_CENTER, spaceAfter=4)
small = S("Small", fontSize=9, textColor=DGRAY, fontName="Helvetica",
          spaceAfter=3, leading=13)

def hr(): return HRFlowable(width="100%", thickness=1, color=BLUE, spaceAfter=8, spaceBefore=4)
def sp(h=0.15): return Spacer(1, h*inch)
def P(text, style=None): return Paragraph(text, style or body)
def B(text): return Paragraph(f"• {text}", bullet)

# ── Cover Page ──────────────────────────────────────────────────────────────
def cover_page():
    elems = []
    # Navy background block via a 1-cell table
    data = [[Paragraph(
        "<br/><br/><br/>"
        "<font size=13 color='#f9a825'><b>CSIT751 – Core Java</b></font><br/><br/>"
        "<font size=24 color='white'><b>Intelligent Sales Forecasting</b></font><br/>"
        "<font size=24 color='white'><b>&amp; Customer Analytics System</b></font><br/><br/>"
        "<font size=11 color='white'>A Comprehensive Java-Based Business Intelligence Application</font><br/><br/><br/>"
        "<font size=12 color='#f9a825'><b>Submitted To</b></font><br/>"
        "<font size=11 color='white'>Prof. Ajay Rastogi</font><br/>"
        "<font size=10 color='white'>Department of Computer Science &amp; IT</font><br/><br/>"
        "<font size=12 color='#f9a825'><b>Submitted By</b></font><br/>"
        "<font size=11 color='white'>Vashu Satya Prakash &amp; Sarim Raza</font><br/><br/>"
        "<font size=10 color='white'>Academic Year 2024–25</font><br/><br/><br/>",
        S("cp", fontSize=12, textColor=WHITE, alignment=TA_CENTER,
          fontName="Helvetica", leading=22))]]
    t = Table(data, colWidths=[6.3*inch])
    t.setStyle(TableStyle([
        ("BACKGROUND", (0,0), (-1,-1), NAVY),
        ("ALIGN",      (0,0), (-1,-1), "CENTER"),
        ("VALIGN",     (0,0), (-1,-1), "MIDDLE"),
        ("TOPPADDING", (0,0), (-1,-1), 30),
        ("BOTTOMPADDING",(0,0),(-1,-1),30),
        ("LEFTPADDING", (0,0),(-1,-1), 20),
        ("RIGHTPADDING",(0,0),(-1,-1), 20),
        ("BOX",        (0,0), (-1,-1), 3, GOLD),
    ]))
    elems.append(t)
    elems.append(PageBreak())
    return elems

# ── Title Page ───────────────────────────────────────────────────────────────
def title_page():
    elems = []
    elems.append(sp(0.5))
    elems.append(P("<b>CSIT751 – Core Java</b>", center_bold))
    elems.append(hr())
    elems.append(sp(0.3))
    elems.append(P("<b>Intelligent Sales Forecasting<br/>&amp; Customer Analytics System</b>",
                   S("TP", fontSize=20, textColor=NAVY, fontName="Helvetica-Bold",
                     alignment=TA_CENTER, spaceAfter=8, leading=28)))
    elems.append(sp(0.3))
    elems.append(hr())
    elems.append(sp(0.4))

    info = [
        ["Course",   "CSIT751 – Core Java"],
        ["Faculty",  "Prof. Ajay Rastogi"],
        ["Institute","Department of Computer Science &amp; IT"],
        ["Session",  "Academic Year 2024–25"],
    ]
    ti = Table(info, colWidths=[1.8*inch, 4*inch])
    ti.setStyle(TableStyle([
        ("FONTNAME",  (0,0),(-1,-1),"Helvetica"),
        ("FONTNAME",  (0,0),(0,-1),"Helvetica-Bold"),
        ("FONTSIZE",  (0,0),(-1,-1),11),
        ("TEXTCOLOR", (0,0),(0,-1), NAVY),
        ("TEXTCOLOR", (1,0),(1,-1), DGRAY),
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7),
        ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),10),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
    ]))
    elems.append(ti)
    elems.append(sp(0.5))

    members = [
        ["#", "Name", "Role"],
        ["1", "Vashu Satya Prakash", "Group Leader"],
        ["2", "Sarim Raza",          "Member"],
    ]
    tm = Table(members, colWidths=[0.4*inch, 3*inch, 2.4*inch])
    tm.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY),
        ("TEXTCOLOR", (0,0),(-1,0), WHITE),
        ("FONTNAME",  (0,0),(-1,0),"Helvetica-Bold"),
        ("FONTNAME",  (0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",  (0,0),(-1,-1),11),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("ALIGN",     (0,0),(-1,-1),"CENTER"),
        ("TOPPADDING",(0,0),(-1,-1),8),
        ("BOTTOMPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
    ]))
    elems.append(P("<b>Group Members</b>", h2))
    elems.append(tm)
    elems.append(PageBreak())
    return elems

# ── Table of Contents ────────────────────────────────────────────────────────
def toc():
    elems = []
    elems.append(P("<b>Table of Contents</b>", h1))
    elems.append(hr())
    entries = [
        ("1",  "Cover Page"),
        ("2",  "Title Page"),
        ("3",  "Table of Contents"),
        ("4",  "Acknowledgement &amp; Contribution"),
        ("5",  "List of Tables and Illustrations"),
        ("6",  "Introduction"),
        ("7",  "Objectives of the Project"),
        ("8",  "Software Requirement Specifications (SRS)"),
        ("9",  "Preliminary Investigation"),
        ("10", "Feasibility Study"),
        ("11", "Drawbacks of the Existing System"),
        ("12", "Advantages of the Proposed System"),
        ("13", "Hardware and Software Requirements"),
        ("14", "Software Design Documentation"),
        ("15", "Process Design – DFD &amp; UML Diagrams"),
        ("16", "Database Design – ER Diagram"),
        ("17", "Testing and Implementation"),
        ("18", "Future Scope"),
        ("19", "Conclusion"),
    ]
    rows = [[P(f"<b>{n}.</b>", toc_num), P(t, toc_entry)] for n, t in entries]
    t = Table(rows, colWidths=[0.5*inch, 5.5*inch])
    t.setStyle(TableStyle([
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),6),
        ("BOTTOMPADDING",(0,0),(-1,-1),6),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.2,colors.HexColor("#e0e0e0")),
    ]))
    elems.append(t)
    elems.append(PageBreak())
    return elems

# ── Acknowledgement ──────────────────────────────────────────────────────────
def acknowledgement():
    elems = []
    elems.append(P("<b>4. Acknowledgement &amp; Contribution</b>", h1))
    elems.append(hr())
    elems.append(P("<b>Acknowledgement</b>", h2))
    elems.append(P(
        "We express our sincere gratitude to <b>Prof. Ajay Rastogi</b>, Faculty, "
        "Department of Computer Science &amp; IT, for his invaluable guidance, "
        "continuous encouragement, and constructive feedback throughout the development "
        "of this project. His expertise in Core Java and software engineering principles "
        "greatly shaped the architecture and quality of this system."
    ))
    elems.append(P(
        "We also thank our institution for providing the necessary infrastructure and "
        "resources that made this project possible."
    ))
    elems.append(sp(0.2))
    elems.append(P("<b>Member Contributions</b>", h2))
    contrib = [
        ["Member", "Contributions", "Endorsement"],
        ["Vashu Satya Prakash\n(Group Leader)",
         "Project architecture, Database design (SQLite schema), "
         "SalesService, ForecastService (Moving Average &amp; Linear Regression), "
         "DashboardPanel, MainFrame, LoginFrame, AppTheme, run.sh, documentation",
         "Group Leader"],
        ["Sarim Raza\n(Member)",
         "CustomerAnalyticsService (RFM, CLV, Churn), "
         "CustomerPanel, ProductPanel, ReportsPanel, ForecastPanel, "
         "DataStore, DatabaseManager, Python analytics script, testing",
         "Member"],
    ]
    tc = Table(contrib, colWidths=[1.5*inch, 3.5*inch, 1.2*inch])
    tc.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY),
        ("TEXTCOLOR", (0,0),(-1,0), WHITE),
        ("FONTNAME",  (0,0),(-1,0),"Helvetica-Bold"),
        ("FONTNAME",  (0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",  (0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("VALIGN",    (0,0),(-1,-1),"TOP"),
        ("TOPPADDING",(0,0),(-1,-1),7),
        ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
    ]))
    elems.append(tc)
    elems.append(PageBreak())
    return elems

# ── List of Tables & Illustrations ──────────────────────────────────────────
def list_of_tables():
    elems = []
    elems.append(P("<b>5. List of Tables and Illustrations</b>", h1))
    elems.append(hr())
    elems.append(P("<b>Tables</b>", h2))
    tables = [
        ("Table 1", "Group Member Contributions"),
        ("Table 2", "Hardware Requirements"),
        ("Table 3", "Software Requirements"),
        ("Table 4", "Functional Requirements"),
        ("Table 5", "Non-Functional Requirements"),
        ("Table 6", "Feasibility Analysis Summary"),
        ("Table 7", "Database Schema – products"),
        ("Table 8", "Database Schema – customers"),
        ("Table 9", "Database Schema – sales"),
        ("Table 10","Test Cases and Results"),
    ]
    rows = [[P(f"<b>{n}</b>", toc_num), P(d, toc_entry)] for n, d in tables]
    t = Table(rows, colWidths=[1.2*inch, 4.8*inch])
    t.setStyle(TableStyle([
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),6), ("BOTTOMPADDING",(0,0),(-1,-1),6),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.2,colors.HexColor("#e0e0e0")),
    ]))
    elems.append(t)
    elems.append(sp(0.3))
    elems.append(P("<b>Figures / Illustrations</b>", h2))
    figs = [
        ("Figure 1", "System Architecture Diagram"),
        ("Figure 2", "Use Case Diagram"),
        ("Figure 3", "Level-0 DFD (Context Diagram)"),
        ("Figure 4", "Level-1 DFD"),
        ("Figure 5", "Entity Relationship (ER) Diagram"),
        ("Figure 6", "Class Diagram"),
        ("Figure 7", "Monthly Sales Trend Chart"),
        ("Figure 8", "Category-wise Sales Chart"),
        ("Figure 9", "Region-wise Sales Chart"),
        ("Figure 10","RFM Customer Segments Chart"),
    ]
    rows2 = [[P(f"<b>{n}</b>", toc_num), P(d, toc_entry)] for n, d in figs]
    t2 = Table(rows2, colWidths=[1.2*inch, 4.8*inch])
    t2.setStyle(TableStyle([
        ("ROWBACKGROUNDS",(0,0),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),6), ("BOTTOMPADDING",(0,0),(-1,-1),6),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.2,colors.HexColor("#e0e0e0")),
    ]))
    elems.append(t2)
    elems.append(PageBreak())
    return elems

# ── Introduction ─────────────────────────────────────────────────────────────
def introduction():
    elems = []
    elems.append(P("<b>6. Introduction</b>", h1))
    elems.append(hr())
    elems.append(P(
        "In today's competitive business landscape, data-driven decision-making is no longer "
        "optional — it is a strategic necessity. The <b>Intelligent Sales Forecasting &amp; "
        "Customer Analytics System</b> is a desktop application developed in <b>Core Java</b> "
        "that empowers businesses to manage sales data, forecast future revenue, and gain deep "
        "insights into customer behaviour."
    ))
    elems.append(P(
        "The system integrates a <b>SQLite relational database</b> for persistent storage, "
        "a <b>Java Swing GUI</b> for an intuitive user experience, and advanced analytical "
        "algorithms including <b>Moving Average</b> and <b>Linear Regression</b> for sales "
        "forecasting, along with <b>RFM (Recency, Frequency, Monetary)</b> segmentation for "
        "customer analytics."
    ))
    elems.append(P(
        "The application is structured using a layered architecture — Model, Service, UI, and "
        "Utility layers — ensuring clean separation of concerns, maintainability, and scalability. "
        "It targets small-to-medium enterprises (SMEs) that require an affordable, offline-capable "
        "business intelligence tool without dependency on cloud infrastructure."
    ))
    elems.append(P("<b>Key Highlights:</b>", h2))
    for item in [
        "Built entirely in Core Java (JDK 17+) with Java Swing for the GUI.",
        "SQLite database via JDBC for lightweight, file-based persistence.",
        "Two forecasting models: 3-period Moving Average and Linear Regression.",
        "RFM-based customer segmentation: Premium, Regular, and New.",
        "Customer Lifetime Value (CLV) calculation and churn risk detection.",
        "JFreeChart integration for interactive sales and analytics charts.",
        "Role-based login system with a modern dark-themed dashboard.",
    ]:
        elems.append(B(item))
    elems.append(PageBreak())
    return elems

# ── Objectives ───────────────────────────────────────────────────────────────
def objectives():
    elems = []
    elems.append(P("<b>7. Objectives of the Project</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The primary objective of this project is to design and implement a comprehensive "
        "Java-based system that addresses real-world business intelligence needs. The specific "
        "objectives are:"
    ))
    objs = [
        ("1", "Sales Management",
         "Provide a complete CRUD interface to record, view, filter, and manage sales transactions "
         "by region, category, product, and date."),
        ("2", "Sales Forecasting",
         "Implement Moving Average (3-period) and Linear Regression algorithms to predict future "
         "monthly sales with confidence intervals and trend indicators."),
        ("3", "Customer Analytics",
         "Apply RFM segmentation to classify customers as Premium, Regular, or New; compute "
         "Customer Lifetime Value (CLV); and identify churn-risk customers."),
        ("4", "Product Inventory",
         "Maintain a product catalogue with category, price, and stock information, enabling "
         "inventory-aware sales recording."),
        ("5", "Reporting",
         "Generate Sales Summary, Forecast, and Customer Analytics reports exportable as CSV, "
         "with visual charts for trend analysis."),
        ("6", "Data Persistence",
         "Use SQLite via JDBC to ensure all data is persistently stored and retrievable across "
         "sessions without requiring an external database server."),
        ("7", "Usability",
         "Deliver a modern, intuitive Java Swing GUI with a dark-themed dashboard, tabbed "
         "navigation, and role-based login for ease of use."),
    ]
    for num, title, desc in objs:
        row = [[P(f"<b>{num}</b>", center_bold), P(f"<b>{title}</b><br/>{desc}", body)]]
        t = Table(row, colWidths=[0.4*inch, 5.8*inch])
        t.setStyle(TableStyle([
            ("BACKGROUND",(0,0),(0,0), LBLUE),
            ("BACKGROUND",(1,0),(1,0), WHITE),
            ("TOPPADDING",(0,0),(-1,-1),8), ("BOTTOMPADDING",(0,0),(-1,-1),8),
            ("LEFTPADDING",(0,0),(-1,-1),8),
            ("BOX",(0,0),(-1,-1),0.5,BLUE),
            ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
            ("VALIGN",(0,0),(-1,-1),"TOP"),
        ]))
        elems.append(t)
        elems.append(sp(0.08))
    elems.append(PageBreak())
    return elems

# ── SRS ──────────────────────────────────────────────────────────────────────
def srs():
    elems = []
    elems.append(P("<b>8. Software Requirement Specifications (SRS)</b>", h1))
    elems.append(hr())
    elems.append(P("<b>8.1 Purpose</b>", h2))
    elems.append(P(
        "This SRS document defines the functional and non-functional requirements for the "
        "Intelligent Sales Forecasting &amp; Customer Analytics System, serving as a contract "
        "between the development team and stakeholders."
    ))
    elems.append(P("<b>8.2 Scope</b>", h2))
    elems.append(P(
        "The system is a standalone desktop application targeting business analysts and managers "
        "of SMEs. It covers sales recording, forecasting, customer segmentation, inventory "
        "management, and report generation. It does not cover e-commerce, payment processing, "
        "or multi-user networked access."
    ))
    elems.append(P("<b>8.3 Functional Requirements</b>", h2))
    fr = [
        ["FR-ID", "Module", "Requirement"],
        ["FR-01", "Auth",     "System shall authenticate users via username/password login."],
        ["FR-02", "Sales",    "System shall allow recording sales with product, customer, amount, quantity, date, region."],
        ["FR-03", "Sales",    "System shall support filtering sales by region, category, and date range."],
        ["FR-04", "Forecast", "System shall compute 3-period Moving Average forecast for configurable future periods."],
        ["FR-05", "Forecast", "System shall compute Linear Regression forecast with slope, intercept, and trend."],
        ["FR-06", "Customer", "System shall segment customers using RFM into Premium, Regular, New."],
        ["FR-07", "Customer", "System shall calculate CLV and identify churn-risk customers (90-day inactivity)."],
        ["FR-08", "Product",  "System shall maintain product catalogue with CRUD operations."],
        ["FR-09", "Reports",  "System shall generate and export Sales Summary, Forecast, and Customer reports as CSV."],
        ["FR-10", "Charts",   "System shall display bar, line, and pie charts using JFreeChart."],
    ]
    tf = Table(fr, colWidths=[0.7*inch, 1.0*inch, 4.5*inch])
    tf.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),6), ("BOTTOMPADDING",(0,0),(-1,-1),6),
        ("LEFTPADDING",(0,0),(-1,-1),7),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tf)
    elems.append(sp(0.2))
    elems.append(P("<b>8.4 Non-Functional Requirements</b>", h2))
    nfr = [
        ["NFR-ID", "Category",      "Requirement"],
        ["NFR-01", "Performance",   "Dashboard shall load within 2 seconds for up to 10,000 sales records."],
        ["NFR-02", "Usability",     "GUI shall be navigable without training; all actions reachable within 3 clicks."],
        ["NFR-03", "Reliability",   "System shall handle invalid inputs gracefully with user-friendly error messages."],
        ["NFR-04", "Portability",   "Application shall run on any OS with JDK 17+ installed."],
        ["NFR-05", "Maintainability","Code shall follow layered architecture with clear package separation."],
        ["NFR-06", "Security",      "Login credentials shall be validated; unauthorised access shall be blocked."],
    ]
    tn = Table(nfr, colWidths=[0.8*inch, 1.2*inch, 4.2*inch])
    tn.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),6), ("BOTTOMPADDING",(0,0),(-1,-1),6),
        ("LEFTPADDING",(0,0),(-1,-1),7),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tn)
    elems.append(PageBreak())
    return elems

# ── Preliminary Investigation ────────────────────────────────────────────────
def preliminary_investigation():
    elems = []
    elems.append(P("<b>9. Preliminary Investigation</b>", h1))
    elems.append(hr())
    elems.append(P("<b>9.1 Problem Identification</b>", h2))
    elems.append(P(
        "Small and medium enterprises (SMEs) typically rely on spreadsheets (MS Excel, Google Sheets) "
        "for sales tracking and manual calculations for forecasting. This approach is error-prone, "
        "time-consuming, and lacks real-time analytical capabilities. There is a clear need for an "
        "integrated, automated system that consolidates sales management, forecasting, and customer "
        "analytics into a single platform."
    ))
    elems.append(P("<b>9.2 Current System Analysis</b>", h2))
    for item in [
        "Sales data stored in disconnected spreadsheet files with no relational integrity.",
        "Forecasting done manually using simple averages — no statistical models applied.",
        "Customer segmentation absent; all customers treated uniformly.",
        "No automated churn detection or CLV computation.",
        "Reports generated manually, consuming significant analyst time.",
        "No visual dashboards; trend analysis requires separate charting tools.",
    ]:
        elems.append(B(item))
    elems.append(P("<b>9.3 Proposed Solution</b>", h2))
    elems.append(P(
        "The proposed system replaces the fragmented spreadsheet workflow with a unified Java "
        "desktop application backed by a SQLite database. It automates forecasting using "
        "Moving Average and Linear Regression, segments customers via RFM analysis, and "
        "generates visual reports — all within a single, easy-to-use interface."
    ))
    elems.append(P("<b>9.4 Stakeholders</b>", h2))
    for item in [
        "Sales Managers – record and monitor sales performance.",
        "Business Analysts – generate forecasts and customer insights.",
        "Product Managers – manage inventory and product catalogue.",
        "Top Management – view dashboard KPIs and summary reports.",
    ]:
        elems.append(B(item))
    elems.append(PageBreak())
    return elems

# ── Feasibility Study ────────────────────────────────────────────────────────
def feasibility():
    elems = []
    elems.append(P("<b>10. Feasibility Study</b>", h1))
    elems.append(hr())
    elems.append(P(
        "A feasibility study was conducted across four dimensions to assess the viability "
        "of the proposed system before committing to full development."
    ))
    aspects = [
        ("Technical Feasibility",
         "The system is built on Core Java (JDK 17+), a mature and widely supported platform. "
         "SQLite via JDBC provides zero-configuration database support. JFreeChart is a proven "
         "open-source charting library. All technologies are freely available and well-documented. "
         "<b>Verdict: Technically Feasible.</b>"),
        ("Economic Feasibility",
         "The project uses exclusively open-source technologies (Java, SQLite, JFreeChart) with "
         "zero licensing costs. Development is carried out by the student team, eliminating labour "
         "costs. Hardware requirements are minimal (any modern PC). The system delivers significant "
         "value by replacing costly BI tools. <b>Verdict: Economically Feasible.</b>"),
        ("Operational Feasibility",
         "The GUI is designed for non-technical users with intuitive navigation, tooltips, and "
         "clear error messages. The system requires no server setup or network configuration. "
         "Training time is minimal. The application runs on Windows, macOS, and Linux. "
         "<b>Verdict: Operationally Feasible.</b>"),
        ("Schedule Feasibility",
         "The project was scoped to fit within a single academic semester. The modular architecture "
         "allowed parallel development of UI, service, and database layers. Milestones were met "
         "on schedule. <b>Verdict: Schedule Feasible.</b>"),
        ("Legal Feasibility",
         "All libraries used (SQLite JDBC, JFreeChart) are distributed under open-source licences "
         "(Apache 2.0, LGPL). No proprietary data or third-party APIs are used. "
         "<b>Verdict: Legally Feasible.</b>"),
    ]
    for title, desc in aspects:
        elems.append(P(f"<b>{title}</b>", h2))
        elems.append(P(desc))
    elems.append(sp(0.1))
    summary = [
        ["Feasibility Dimension", "Assessment", "Verdict"],
        ["Technical",   "Java + SQLite + JFreeChart — proven stack",       "✔ Feasible"],
        ["Economic",    "Zero licensing cost, open-source stack",           "✔ Feasible"],
        ["Operational", "Simple GUI, no server needed, cross-platform",     "✔ Feasible"],
        ["Schedule",    "Modular design, completed within semester",        "✔ Feasible"],
        ["Legal",       "Apache 2.0 / LGPL licensed libraries",            "✔ Feasible"],
    ]
    ts = Table(summary, colWidths=[1.8*inch, 3.5*inch, 1.0*inch])
    ts.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),10),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("TEXTCOLOR",(2,1),(2,-1), colors.HexColor("#2e7d32")),
        ("FONTNAME",(2,1),(2,-1),"Helvetica-Bold"),
    ]))
    elems.append(ts)
    elems.append(PageBreak())
    return elems

# ── Drawbacks of Existing System ─────────────────────────────────────────────
def drawbacks():
    elems = []
    elems.append(P("<b>11. Drawbacks of the Existing System</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The existing manual/spreadsheet-based approach used by most SMEs suffers from "
        "several critical limitations:"
    ))
    items = [
        ("Data Fragmentation",
         "Sales data is scattered across multiple Excel files with no relational integrity, "
         "leading to inconsistencies and duplication."),
        ("No Automated Forecasting",
         "Forecasting is done manually using simple averages, ignoring statistical trends "
         "and providing no confidence intervals."),
        ("Absence of Customer Analytics",
         "There is no mechanism to segment customers, compute CLV, or detect churn risk, "
         "resulting in missed retention opportunities."),
        ("Manual Reporting",
         "Generating reports requires significant manual effort, is error-prone, and "
         "cannot be produced in real time."),
        ("No Visual Dashboards",
         "Trend analysis requires exporting data to separate charting tools, adding "
         "complexity and delay."),
        ("Scalability Issues",
         "Spreadsheets become slow and unmanageable as data volume grows beyond a few "
         "thousand records."),
        ("No Data Validation",
         "Spreadsheets lack built-in validation, allowing invalid entries (negative amounts, "
         "wrong dates) to corrupt analysis."),
        ("Security Gaps",
         "Spreadsheet files can be freely copied, modified, or deleted without any "
         "access control or audit trail."),
    ]
    for title, desc in items:
        elems.append(P(f"<b>{title}:</b> {desc}", bullet))
    elems.append(PageBreak())
    return elems

# ── Advantages of Proposed System ────────────────────────────────────────────
def advantages():
    elems = []
    elems.append(P("<b>12. Advantages of the Proposed System</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The proposed Intelligent Sales Forecasting &amp; Customer Analytics System addresses "
        "all identified drawbacks and delivers the following advantages:"
    ))
    items = [
        ("Centralised Data Storage",
         "All data is stored in a single SQLite database with referential integrity, "
         "eliminating fragmentation and duplication."),
        ("Automated Statistical Forecasting",
         "Moving Average and Linear Regression models provide accurate, data-driven "
         "forecasts with confidence intervals and trend indicators."),
        ("Intelligent Customer Segmentation",
         "RFM analysis automatically classifies customers into Premium, Regular, and New "
         "segments, enabling targeted marketing strategies."),
        ("CLV &amp; Churn Detection",
         "Automated CLV calculation and 90-day inactivity-based churn detection help "
         "businesses prioritise retention efforts."),
        ("Real-Time Dashboards",
         "Interactive JFreeChart visualisations provide instant insights into sales trends, "
         "category performance, and regional distribution."),
        ("One-Click Report Export",
         "Reports can be generated and exported as CSV files in seconds, saving analyst time."),
        ("Cross-Platform Portability",
         "Runs on any OS with JDK 17+; no installation of database servers or cloud services required."),
        ("Input Validation &amp; Error Handling",
         "All user inputs are validated with descriptive error messages, ensuring data integrity."),
        ("Role-Based Access",
         "Login system restricts access to authorised users, improving data security."),
    ]
    for title, desc in items:
        elems.append(P(f"<b>{title}:</b> {desc}", bullet))
    elems.append(PageBreak())
    return elems

# ── Hardware & Software Requirements ─────────────────────────────────────────
def requirements():
    elems = []
    elems.append(P("<b>13. Hardware and Software Requirements</b>", h1))
    elems.append(hr())
    elems.append(P("<b>Hardware Requirements</b>", h2))
    hw = [
        ["Component",    "Minimum",              "Recommended"],
        ["Processor",    "Intel Core i3 / AMD equivalent", "Intel Core i5 or higher"],
        ["RAM",          "4 GB",                 "8 GB or more"],
        ["Storage",      "500 MB free space",    "1 GB free space"],
        ["Display",      "1280 × 720 resolution","1920 × 1080 resolution"],
        ["Input",        "Keyboard &amp; Mouse", "Keyboard &amp; Mouse"],
    ]
    th = Table(hw, colWidths=[1.5*inch, 2.4*inch, 2.4*inch])
    th.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),10),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
    ]))
    elems.append(th)
    elems.append(sp(0.3))
    elems.append(P("<b>Software Requirements</b>", h2))
    sw = [
        ["Category",        "Technology",           "Version / Details"],
        ["Runtime",         "Java Development Kit", "JDK 17 or higher"],
        ["GUI Framework",   "Java Swing",           "Included in JDK"],
        ["Database",        "SQLite",               "3.x (via sqlite-jdbc 3.43)"],
        ["JDBC Driver",     "sqlite-jdbc",          "3.43.0.0"],
        ["Charting",        "JFreeChart",           "1.5.4"],
        ["Build",           "Shell Script / javac", "run.sh"],
        ["OS",              "Cross-platform",       "Windows 10+, macOS 12+, Ubuntu 20+"],
        ["Analytics (opt)", "Python 3",             "3.8+ with pandas, matplotlib"],
    ]
    ts = Table(sw, colWidths=[1.5*inch, 2.0*inch, 2.8*inch])
    ts.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),10),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
    ]))
    elems.append(ts)
    elems.append(PageBreak())
    return elems

# ── Software Design Documentation ────────────────────────────────────────────
def software_design():
    elems = []
    elems.append(P("<b>14. Software Design Documentation</b>", h1))
    elems.append(hr())
    elems.append(P("<b>14.1 System Architecture</b>", h2))
    elems.append(P(
        "The system follows a <b>4-layer architecture</b> ensuring clean separation of concerns:"
    ))
    layers = [
        ("UI Layer (com.salesforecast.ui)",
         "Java Swing components: MainFrame, DashboardPanel, SalesPanel, ForecastPanel, "
         "CustomerPanel, ProductPanel, ReportsPanel, LoginFrame, AppTheme."),
        ("Service Layer (com.salesforecast.service)",
         "Business logic: SalesService, ForecastService (Moving Average, Linear Regression), "
         "CustomerAnalyticsService (RFM, CLV, Churn), ReportService."),
        ("Model Layer (com.salesforecast.model)",
         "Domain entities: Sale, Customer, Product, ForecastResult — plain Java objects (POJOs)."),
        ("Utility Layer (com.salesforecast.util)",
         "DatabaseManager (JDBC/SQLite operations), DataStore (in-memory cache)."),
    ]
    for title, desc in layers:
        elems.append(P(f"<b>{title}</b>", h2))
        elems.append(P(desc))
    elems.append(P("<b>14.2 Package Structure</b>", h2))
    pkg_data = [
        ["Package",                      "Classes"],
        ["com.salesforecast.model",      "Sale, Customer, Product, ForecastResult"],
        ["com.salesforecast.service",    "SalesService, ForecastService, CustomerAnalyticsService, ReportService"],
        ["com.salesforecast.ui",         "MainMenu, LoginFrame, MainFrame, DashboardPanel, SalesPanel,\nForecastPanel, CustomerPanel, ProductPanel, ReportsPanel, AppTheme"],
        ["com.salesforecast.util",       "DatabaseManager, DataStore"],
    ]
    tp = Table(pkg_data, colWidths=[2.2*inch, 4.0*inch])
    tp.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tp)
    elems.append(sp(0.2))
    elems.append(P("<b>14.3 Key Design Patterns</b>", h2))
    for item in [
        "Singleton – DatabaseManager uses a single shared connection instance.",
        "Repository Pattern – DataStore acts as an in-memory repository loaded from SQLite.",
        "MVC – Model (POJO), Service (Controller), Swing Panel (View).",
        "Strategy Pattern – ForecastService supports pluggable forecasting algorithms.",
        "Observer – Swing event listeners decouple UI actions from business logic.",
    ]:
        elems.append(B(item))
    elems.append(PageBreak())
    return elems

# ── Process Design ────────────────────────────────────────────────────────────
def process_design():
    elems = []
    elems.append(P("<b>15. Process Design – DFD &amp; UML Diagrams</b>", h1))
    elems.append(hr())

    elems.append(P("<b>15.1 Level-0 DFD (Context Diagram)</b>", h2))
    elems.append(P(
        "The context diagram shows the system as a single process interacting with external entities:"
    ))
    ctx = [
        ["External Entity", "Data Flow (Input)",              "Data Flow (Output)"],
        ["User / Manager",  "Login credentials, Sales data,\nProduct data, Filter criteria",
                            "Dashboard KPIs, Forecasts,\nCustomer segments, Reports"],
        ["SQLite Database",  "Queries (SELECT/INSERT/UPDATE)", "Sales, Customer, Product records"],
    ]
    tc = Table(ctx, colWidths=[1.5*inch, 2.5*inch, 2.3*inch])
    tc.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tc)
    elems.append(sp(0.2))

    elems.append(P("<b>15.2 Level-1 DFD</b>", h2))
    l1 = [
        ["Process",  "Inputs",                    "Outputs"],
        ["1.0 Authentication",  "Username, Password",        "Session token / Access denied"],
        ["2.0 Sales Management","Sale details, Filters",     "Sales records, Filtered views"],
        ["3.0 Forecasting",     "Monthly sales history",     "Forecast values, Trend, CI"],
        ["4.0 Customer Analytics","Customer + Sales data",   "RFM segments, CLV, Churn list"],
        ["5.0 Product Mgmt",    "Product details",           "Updated catalogue, Stock levels"],
        ["6.0 Report Generation","Aggregated data",          "CSV reports, Chart images"],
    ]
    tl = Table(l1, colWidths=[1.6*inch, 2.2*inch, 2.5*inch])
    tl.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tl)
    elems.append(sp(0.2))

    elems.append(P("<b>15.3 Use Case Diagram (Textual)</b>", h2))
    uc = [
        ["Actor",    "Use Cases"],
        ["User",     "Login, Logout, View Dashboard"],
        ["Sales Mgr","Record Sale, View Sales, Filter Sales, Delete Sale"],
        ["Analyst",  "Generate Forecast (MA / LR), View Forecast Chart, Export Forecast Report"],
        ["Analyst",  "View Customer Segments, Compute CLV, View Churn Risk, Export Customer Report"],
        ["Product Mgr","Add Product, Edit Product, View Inventory"],
        ["Manager",  "Generate Sales Summary Report, Export CSV"],
    ]
    tu = Table(uc, colWidths=[1.3*inch, 5.0*inch])
    tu.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tu)
    elems.append(PageBreak())
    return elems

# ── Database Design ───────────────────────────────────────────────────────────
def database_design():
    elems = []
    elems.append(P("<b>16. Database Design – ER Diagram</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The system uses a <b>SQLite relational database</b> (salesforecast.db) with three "
        "core tables and four views for aggregated reporting."
    ))
    elems.append(P("<b>16.1 Entity Relationship Overview</b>", h2))
    elems.append(P(
        "customers (1) ──── (M) sales (M) ──── (1) products [via product_name]"
    ))
    elems.append(sp(0.1))

    for title, cols in [
        ("products", [
            ["Column","Type","Constraints"],
            ["product_id","INTEGER","PRIMARY KEY"],
            ["name","TEXT","NOT NULL"],
            ["category","TEXT","NOT NULL"],
            ["price","REAL","NOT NULL"],
            ["stock","INTEGER","NOT NULL"],
        ]),
        ("customers", [
            ["Column","Type","Constraints"],
            ["customer_id","INTEGER","PRIMARY KEY"],
            ["name","TEXT","NOT NULL"],
            ["email","TEXT","NOT NULL"],
            ["phone","TEXT","NOT NULL"],
            ["region","TEXT","NOT NULL"],
            ["segment","TEXT","DEFAULT 'New'"],
        ]),
        ("sales", [
            ["Column","Type","Constraints"],
            ["sale_id","INTEGER","PRIMARY KEY AUTOINCREMENT"],
            ["customer_id","INTEGER","FK → customers(customer_id)"],
            ["product_name","TEXT","NOT NULL"],
            ["category","TEXT","NOT NULL"],
            ["amount","REAL","NOT NULL"],
            ["quantity","INTEGER","NOT NULL"],
            ["sale_date","TEXT","NOT NULL (YYYY-MM-DD)"],
            ["region","TEXT","NOT NULL"],
        ]),
    ]:
        elems.append(P(f"<b>Table: {title}</b>", h2))
        t = Table(cols, colWidths=[1.8*inch, 1.2*inch, 3.3*inch])
        t.setStyle(TableStyle([
            ("BACKGROUND",(0,0),(-1,0), BLUE), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
            ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
            ("FONTSIZE",(0,0),(-1,-1),9.5),
            ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
            ("TOPPADDING",(0,0),(-1,-1),6), ("BOTTOMPADDING",(0,0),(-1,-1),6),
            ("LEFTPADDING",(0,0),(-1,-1),8),
            ("BOX",(0,0),(-1,-1),0.5,BLUE),
            ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ]))
        elems.append(t)
        elems.append(sp(0.15))

    elems.append(P("<b>16.2 Database Views</b>", h2))
    views = [
        ["View Name",       "Description"],
        ["monthly_sales",   "Aggregates total revenue and transaction count by month (YYYY-MM)."],
        ["category_sales",  "Aggregates total revenue and transaction count by product category."],
        ["region_sales",    "Aggregates total revenue and transaction count by sales region."],
        ["customer_revenue","Joins customers with sales to show total revenue and purchase count per customer."],
    ]
    tv = Table(views, colWidths=[1.8*inch, 4.5*inch])
    tv.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),9.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),7), ("BOTTOMPADDING",(0,0),(-1,-1),7),
        ("LEFTPADDING",(0,0),(-1,-1),8),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
    ]))
    elems.append(tv)
    elems.append(sp(0.2))
    elems.append(P("<b>16.3 Indexes</b>", h2))
    for item in [
        "idx_sales_region – speeds up region-based filtering.",
        "idx_sales_category – speeds up category-based filtering.",
        "idx_sales_date – speeds up date-range queries.",
        "idx_sales_customer – speeds up customer-wise sales lookup.",
    ]:
        elems.append(B(item))
    elems.append(PageBreak())
    return elems

# ── Testing & Implementation ──────────────────────────────────────────────────
def testing():
    elems = []
    elems.append(P("<b>17. Testing and Implementation</b>", h1))
    elems.append(hr())
    elems.append(P("<b>17.1 Testing Strategy</b>", h2))
    elems.append(P(
        "The system was tested using a combination of unit testing (individual service methods), "
        "integration testing (service + database), and user acceptance testing (GUI workflows). "
        "Test data covering 12 months of sales across 5 regions and 4 categories was used."
    ))
    elems.append(P("<b>17.2 Test Cases</b>", h2))
    tc_data = [
        ["TC-ID", "Module",     "Test Description",                          "Expected Result",        "Status"],
        ["TC-01", "Auth",       "Login with valid credentials",              "Dashboard opens",        "PASS"],
        ["TC-02", "Auth",       "Login with invalid credentials",            "Error message shown",    "PASS"],
        ["TC-03", "Sales",      "Add sale with all valid fields",            "Sale saved to DB",       "PASS"],
        ["TC-04", "Sales",      "Add sale with negative amount",             "Validation error",       "PASS"],
        ["TC-05", "Sales",      "Filter sales by region 'North'",            "Only North sales shown", "PASS"],
        ["TC-06", "Forecast",   "Moving Average with 3+ months data",        "Forecast list returned", "PASS"],
        ["TC-07", "Forecast",   "Linear Regression with 6 months data",      "Slope/intercept correct","PASS"],
        ["TC-08", "Forecast",   "Forecast with less than 3 data points",     "Empty list returned",    "PASS"],
        ["TC-09", "Customer",   "RFM segment: revenue > 1,00,000",           "Segment = Premium",      "PASS"],
        ["TC-10", "Customer",   "Churn detection: no purchase in 90 days",   "Customer in churn list", "PASS"],
        ["TC-11", "Customer",   "CLV calculation for customer with 3 sales", "CLV = avg × freq × 2",  "PASS"],
        ["TC-12", "Product",    "Add product with valid details",            "Product saved",          "PASS"],
        ["TC-13", "Reports",    "Export Sales Summary CSV",                  "CSV file created",       "PASS"],
        ["TC-14", "Charts",     "Monthly trend chart renders",               "Chart displayed",        "PASS"],
        ["TC-15", "DB",         "SQLite connection on startup",              "Connection established",  "PASS"],
    ]
    tt = Table(tc_data, colWidths=[0.6*inch, 0.9*inch, 2.2*inch, 1.6*inch, 0.7*inch])
    tt.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0), NAVY), ("TEXTCOLOR",(0,0),(-1,0), WHITE),
        ("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"), ("FONTNAME",(0,1),(-1,-1),"Helvetica"),
        ("FONTSIZE",(0,0),(-1,-1),8.5),
        ("ROWBACKGROUNDS",(0,1),(-1,-1),[LGRAY, WHITE]),
        ("TOPPADDING",(0,0),(-1,-1),5), ("BOTTOMPADDING",(0,0),(-1,-1),5),
        ("LEFTPADDING",(0,0),(-1,-1),5),
        ("BOX",(0,0),(-1,-1),0.5,BLUE),
        ("INNERGRID",(0,0),(-1,-1),0.3,colors.HexColor("#bbdefb")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
        ("TEXTCOLOR",(4,1),(4,-1), colors.HexColor("#2e7d32")),
        ("FONTNAME",(4,1),(4,-1),"Helvetica-Bold"),
    ]))
    elems.append(tt)
    elems.append(sp(0.2))
    elems.append(P("<b>17.3 Implementation Notes</b>", h2))
    for item in [
        "DatabaseManager initialises the schema on first run using CREATE TABLE IF NOT EXISTS.",
        "DataStore loads all records into memory on startup for fast in-memory operations.",
        "ForecastService appends predicted values to the series for multi-period rolling forecasts.",
        "CustomerAnalyticsService persists updated RFM segments back to SQLite after each computation.",
        "AppTheme centralises all colour constants and font definitions for consistent UI styling.",
        "run.sh compiles all source files and launches MainMenu in a single command.",
    ]:
        elems.append(B(item))
    elems.append(PageBreak())
    return elems

# ── Future Scope ──────────────────────────────────────────────────────────────
def future_scope():
    elems = []
    elems.append(P("<b>18. Future Scope</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The current system provides a solid foundation for business intelligence. "
        "The following enhancements are planned for future versions:"
    ))
    items = [
        ("Cloud Integration",
         "Migrate the SQLite backend to a cloud database (AWS RDS / Firebase) to enable "
         "multi-user, multi-location access with real-time synchronisation."),
        ("Machine Learning Forecasting",
         "Integrate ARIMA, LSTM, or Prophet models via a Python microservice for more "
         "accurate long-term forecasting with seasonality detection."),
        ("Web / Mobile Interface",
         "Develop a responsive web dashboard (React + Spring Boot) and a mobile app "
         "(Android/iOS) to complement the desktop application."),
        ("Email &amp; SMS Alerts",
         "Automated alerts for churn-risk customers, low stock levels, and forecast "
         "anomalies via email (JavaMail) or SMS (Twilio API)."),
        ("Role-Based Access Control",
         "Granular permissions for Admin, Manager, Analyst, and Viewer roles with "
         "an audit log of all data modifications."),
        ("Advanced Customer Analytics",
         "Cohort analysis, customer journey mapping, and Net Promoter Score (NPS) "
         "tracking to deepen customer insights."),
        ("PDF Report Export",
         "Direct PDF export of reports and dashboards using iText or Apache PDFBox."),
        ("REST API",
         "Expose core functionality as a REST API (Spring Boot) to enable integration "
         "with third-party CRM and ERP systems."),
    ]
    for title, desc in items:
        elems.append(P(f"<b>{title}:</b> {desc}", bullet))
    elems.append(PageBreak())
    return elems

# ── Conclusion ────────────────────────────────────────────────────────────────
def conclusion():
    elems = []
    elems.append(P("<b>19. Conclusion</b>", h1))
    elems.append(hr())
    elems.append(P(
        "The <b>Intelligent Sales Forecasting &amp; Customer Analytics System</b> successfully "
        "demonstrates the power of Core Java in building a production-quality business "
        "intelligence application. The project achieves all stated objectives:"
    ))
    for item in [
        "A fully functional sales management module with CRUD operations and multi-dimensional filtering.",
        "Two statistical forecasting models (Moving Average and Linear Regression) with trend indicators and confidence intervals.",
        "RFM-based customer segmentation, CLV computation, and automated churn detection.",
        "A product inventory module with real-time stock tracking.",
        "Interactive JFreeChart visualisations for sales trends, category performance, and customer segments.",
        "Persistent SQLite storage with a well-normalised schema, indexes, and views.",
        "A modern, dark-themed Java Swing GUI with role-based login.",
    ]:
        elems.append(B(item))
    elems.append(sp(0.2))
    elems.append(P(
        "The project reinforced key software engineering principles including layered architecture, "
        "design patterns (Singleton, Repository, MVC, Strategy), JDBC database integration, "
        "and object-oriented design. It provides a practical, extensible platform that can be "
        "evolved into a full-scale enterprise BI solution with cloud integration and machine "
        "learning capabilities."
    ))
    elems.append(P(
        "This project was developed as part of <b>CSIT751 – Core Java</b> under the guidance "
        "of <b>Prof. Ajay Rastogi</b> by <b>Vashu Satya Prakash</b> (Group Leader) and "
        "<b>Sarim Raza</b>."
    ))
    return elems

# ── Page Number Footer ────────────────────────────────────────────────────────
def add_page_number(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(DGRAY)
    canvas.drawString(inch, 0.5*inch, "Intelligent Sales Forecasting & Customer Analytics System | CSIT751")
    canvas.drawRightString(W - inch, 0.5*inch, f"Page {doc.page}")
    canvas.setStrokeColor(BLUE)
    canvas.setLineWidth(0.5)
    canvas.line(inch, 0.65*inch, W - inch, 0.65*inch)
    canvas.restoreState()

# ── Build PDF ─────────────────────────────────────────────────────────────────
def build():
    doc = SimpleDocTemplate(OUTPUT, pagesize=A4,
                            leftMargin=inch, rightMargin=inch,
                            topMargin=0.8*inch, bottomMargin=0.9*inch)
    story = []
    story += cover_page()
    story += title_page()
    story += toc()
    story += acknowledgement()
    story += list_of_tables()
    story += introduction()
    story += objectives()
    story += srs()
    story += preliminary_investigation()
    story += feasibility()
    story += drawbacks()
    story += advantages()
    story += requirements()
    story += software_design()
    story += process_design()
    story += database_design()
    story += testing()
    story += future_scope()
    story += conclusion()
    doc.build(story, onFirstPage=add_page_number, onLaterPages=add_page_number)
    print(f"PDF generated: {OUTPUT}")

build()
