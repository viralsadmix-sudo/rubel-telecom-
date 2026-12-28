from html.parser import HTMLParser
from pathlib import Path
import subprocess
import tempfile

class InlineScripts(HTMLParser):
    def __init__(self):
        super().__init__()
        self.capture = False
        self.parts = []
        self.current = []

    def handle_starttag(self, tag, attrs):
        if tag.lower() == "script":
            attrs = dict(attrs)
            self.capture = not attrs.get("src") and attrs.get("type", "").lower() in ("", "text/javascript", "application/javascript", "module")
            self.current = []

    def handle_data(self, data):
        if self.capture:
            self.current.append(data)

    def handle_endtag(self, tag):
        if tag.lower() == "script" and self.capture:
            source = "".join(self.current).strip()
            if source:
                self.parts.append(source)
            self.capture = False
            self.current = []

files = sorted(Path(".").glob("*.html"))
if not files:
    raise SystemExit("No top-level HTML files found")
failed = False
with tempfile.TemporaryDirectory() as tmp:
    for html in files:
        parser = InlineScripts()
        parser.feed(html.read_text(encoding="utf-8"))
        for index, source in enumerate(parser.parts, 1):
            js = Path(tmp) / f"{html.stem}-{index}.js"
            js.write_text(source, encoding="utf-8")
            result = subprocess.run(["node", "--check", str(js)], text=True, capture_output=True)
            if result.returncode:
                failed = True
                print(f"FAIL {html} inline script {index}")
                print(result.stderr)
            else:
                print(f"PASS {html} inline script {index}")
if failed:
    raise SystemExit(1)
print(f"Validated inline JavaScript in {len(files)} HTML files.")
