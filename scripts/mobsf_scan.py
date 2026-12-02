import os
import sys
import time
import json
import subprocess
import urllib.request
import urllib.parse
from pathlib import Path

MOBSF_URL = "http://127.0.0.1:8000"
MOBSF_SECRET_FILE = Path.home() / ".MobSF" / "secret"
PROJECT_ROOT = Path(__file__).parent.parent.resolve()
DEFAULT_APK_PATH = PROJECT_ROOT / "app" / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"
OUTPUT_DIR = PROJECT_ROOT / "build" / "mobsf_reports"

def get_api_key():
    if not MOBSF_SECRET_FILE.exists():
        return None
    try:
        secret = MOBSF_SECRET_FILE.read_bytes().strip()
        import hashlib
        return hashlib.sha256(secret).hexdigest()
    except Exception as e:
        print(f"[-] Failed to read secret file: {e}")
        return None

def is_server_up():
    try:
        req = urllib.request.Request(f"{MOBSF_URL}/")
        with urllib.request.urlopen(req, timeout=3) as resp:
            return resp.status == 200
    except Exception:
        return False

def run_migrations():
    try:
        import django
        os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'mobsf.MobSF.settings')
        django.setup()
        from django.core.management import call_command
        call_command('migrate', verbosity=0)
    except Exception as e:
        print(f"[*] Migrations notice: {e}")

def start_mobsf_server():
    run_migrations()
    print("[*] Starting MobSF server in background...")
    cmd = ["mobsf", "127.0.0.1:8000"]
    proc = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NEW_CONSOLE if os.name == 'nt' else 0)
    
    # Wait for secret file and server ready
    for i in range(40):
        time.sleep(2)
        if is_server_up() and get_api_key():
            print("[+] MobSF server is running and ready!")
            return get_api_key()
        print(f"[*] Waiting for MobSF server startup... ({i+1}/40)")
    
    api_key = get_api_key()
    if not api_key or not is_server_up():
        raise RuntimeError("MobSF server failed to start or write secret file.")
    return api_key

def ensure_server_ready():
    if is_server_up() and get_api_key():
        print("[+] MobSF server is already running.")
        return get_api_key()
    return start_mobsf_server()

def upload_file(apk_path, api_key):
    print(f"[*] Uploading APK: {apk_path}")
    boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW"
    
    with open(apk_path, "rb") as f:
        file_bytes = f.read()
    
    body = bytearray()
    body.extend(f"--{boundary}\r\n".encode('utf-8'))
    body.extend(f'Content-Disposition: form-data; name="file"; filename="{apk_path.name}"\r\n'.encode('utf-8'))
    body.extend(b"Content-Type: application/octet-stream\r\n\r\n")
    body.extend(file_bytes)
    body.extend(b"\r\n")
    body.extend(f"--{boundary}--\r\n".encode('utf-8'))
    
    for attempt in range(5):
        try:
            req = urllib.request.Request(
                f"{MOBSF_URL}/api/v1/upload",
                data=bytes(body),
                headers={
                    "Authorization": api_key,
                    "Content-Type": f"multipart/form-data; boundary={boundary}"
                },
                method="POST"
            )
            with urllib.request.urlopen(req) as resp:
                res_data = json.loads(resp.read().decode('utf-8'))
                print(f"[+] Upload response: {res_data.get('file_name')} (Hash: {res_data.get('hash')})")
                return res_data
        except Exception as e:
            if attempt < 4:
                print(f"[*] Upload attempt {attempt+1} failed ({e}). Retrying in 3s...")
                time.sleep(3)
            else:
                raise

def scan_file(file_hash, api_key):
    print(f"[*] Starting static scan for hash: {file_hash}")
    data = urllib.parse.urlencode({"hash": file_hash}).encode('utf-8')
    req = urllib.request.Request(
        f"{MOBSF_URL}/api/v1/scan",
        data=data,
        headers={"Authorization": api_key, "Content-Type": "application/x-www-form-urlencoded"},
        method="POST"
    )
    with urllib.request.urlopen(req) as resp:
        res_data = json.loads(resp.read().decode('utf-8'))
        print("[+] Scan completed successfully.")
        return res_data

def download_json_report(file_hash, api_key, output_path):
    print("[*] Fetching JSON report...")
    data = urllib.parse.urlencode({"hash": file_hash}).encode('utf-8')
    req = urllib.request.Request(
        f"{MOBSF_URL}/api/v1/report_json",
        data=data,
        headers={"Authorization": api_key, "Content-Type": "application/x-www-form-urlencoded"},
        method="POST"
    )
    for attempt in range(15):
        try:
            with urllib.request.urlopen(req) as resp:
                content = resp.read()
                output_path.write_bytes(content)
                print(f"[+] Saved JSON report to: {output_path}")
                return json.loads(content.decode('utf-8'))
        except urllib.error.HTTPError as e:
            if e.code == 404 and attempt < 14:
                time.sleep(2)
                continue
            raise e

def download_pdf_report(file_hash, api_key, output_path):
    print("[*] Fetching PDF report...")
    data = urllib.parse.urlencode({"hash": file_hash}).encode('utf-8')
    req = urllib.request.Request(
        f"{MOBSF_URL}/api/v1/download_pdf",
        data=data,
        headers={"Authorization": api_key, "Content-Type": "application/x-www-form-urlencoded"},
        method="POST"
    )
    try:
        with urllib.request.urlopen(req) as resp:
            content = resp.read()
            output_path.write_bytes(content)
            print(f"[+] Saved PDF report to: {output_path}")
    except Exception as e:
        print(f"[-] Could not download PDF report: {e}")

def print_summary(report):
    print("\n" + "="*70)
    print("                MOBSF SECURITY SCAN SUMMARY               ")
    print("="*70)
    
    app_name = report.get('app_name', 'N/A')
    package_name = report.get('package_name', 'N/A')
    version = report.get('version_name', 'N/A')
    sdk_min = report.get('min_sdk', 'N/A')
    sdk_target = report.get('target_sdk', 'N/A')
    appsec = report.get('appsec', {})
    score = appsec.get('security_score', report.get('security_score', 'N/A'))
    
    print(f"App Name:       {app_name}")
    print(f"Package Name:   {package_name}")
    print(f"Version:        {version}")
    print(f"Target SDK:     {sdk_target} (Min SDK: {sdk_min})")
    print(f"Security Score: {score}/100")
    print("-" * 70)
    
    manifest = report.get('manifest_analysis', {})
    findings = manifest.get('manifest_findings', [])
    high = 0
    warning = 0
    info = 0
    
    print("\n[!] MANIFEST & SYSTEM SECURITY FINDINGS:")
    for item in findings:
        severity = item.get('severity', '').lower()
        title = item.get('name', item.get('title', '')).replace('<br>', ' ').replace('<strong>', '').replace('</strong>', '')
        desc = item.get('description', '')
        if severity == 'high':
            high += 1
            print(f"\n  [HIGH SEVERITY] {title}\n     Details: {desc}")
        elif severity == 'warning' or severity == 'medium':
            warning += 1
            print(f"\n  [MEDIUM/WARNING] {title}\n     Details: {desc}")
        elif severity == 'info':
            info += 1
            print(f"\n  [INFO] {title}")
            
    permissions = report.get('permissions', {})
    print(f"\n[!] PERMISSIONS DETECTED: {len(permissions)}")
    for perm_name, details in list(permissions.items())[:10]:
        status = details.get('status', 'info')
        print(f"  - {perm_name} [{status}]")
    if len(permissions) > 10:
        print(f"  ... and {len(permissions) - 10} more permissions.")
        
    print("\n" + "="*70)
    print(f"SUMMARY TOTALS: High: {high} | Warning/Medium: {warning} | Info: {info}")
    print("="*70 + "\n")

def main():
    apk_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_APK_PATH
    if not apk_path.exists():
        print(f"[-] APK file not found at: {apk_path}")
        sys.exit(1)
        
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    
    api_key = ensure_server_ready()
    upload_res = upload_file(apk_path, api_key)
    file_hash = upload_res['hash']
    
    scan_res = scan_file(file_hash, api_key)
    json_path = OUTPUT_DIR / "mobsf_report.json"
    pdf_path = OUTPUT_DIR / "mobsf_report.pdf"
    
    report = download_json_report(file_hash, api_key, json_path)
    download_pdf_report(file_hash, api_key, pdf_path)
    
    print_summary(report)

if __name__ == "__main__":
    main()
