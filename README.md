# Boole Software - License Automation & Backend Service

An enterprise-grade License Management and Key Delivery Ecosystem engineered to automate product validation, subscription workflows, and multi-tier deployment. 

The system bridges a frontend WordPress/WooCommerce environment with a secure Java backend utilizing the Quarkus framework and a Linux enterprise server.

---

## 🛠️ Architecture & Tech Stack
* **Backend Framework:** Java (Quarkus Framework)
* **Frontend Integration:** WordPress, WooCommerce Subscriptions, JavaScript (AJAX / Fetch API)
* **Database Engine:** MySQL (Relational Schema Handling Data Architecture)
* **Proxy & Servers:** Nginx, Systemd Daemon Infrastructure, Linux Environment
* **Automation:** Linux Crontab, PHP Sync Utilities

---

## 🚀 Core Features Engineered

### 1. Dynamic Product Mapping & SMTP Delivery
* Engineered an asynchronous mail dispatch wrapper (`MailSender.java`) executing multi-branch routing mappings.
* Transitioned system from static endpoints to support dynamic `ProdID_x` values (e.g., `101` to `105`), fetching specific `.exe` packages autonomously from target asset systems upon payment confirmations.

### 2. High-Performance Validation Logic (Case 2 & Case 4)
* **License Reinstallation Flow:** Developed secure endpoints handling `reinst_chave` conditions. If flagged, keys undergo secure re-validation without altering expiration matrix protocols (`data_vencimento`), mitigating unauthorized license extension exploits.
* **License Recovery System:** Automated key lookup processes using asynchronous AJAX configurations on user panels, restricting automated triggers until explicit visual confirmations are met.

### 3. Database Architecture Enhancements
* Refined transactional reliability on database tables (`chaves`). Implemented structural columns ensuring optimized index states during execution cycles.
* **Automated Cron Engine:** Re-architected nightly background accounting algorithms in internal script modules, replacing static references with isolated, runtime-calculated historical ranges (`yesterday 00:00:00` to `23:59:59`).

---

## 💻 Technical Operations & Maintenance

### Project Compilation Sequence
```bash
# Navigate to deployment directory
cd ~/WebServiceBoole/webservice-viasurbanas-estradas/

# Compile package bypassing local test errors
./mvnw clean package -DskipTests
