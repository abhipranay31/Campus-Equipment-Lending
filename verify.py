"""Run after Maven package. Uses a disposable on-disk H2 database."""
import json, socket, subprocess, tempfile, time
from pathlib import Path
from contextlib import contextmanager
from urllib.request import Request, urlopen
from urllib.error import HTTPError

jar = next(Path("target").glob("campus-equipment-lending-*.jar")).resolve()
with socket.socket() as sock:
    sock.bind(("127.0.0.1", 0))
    port = sock.getsockname()[1]
base = f"http://127.0.0.1:{port}/api/"

def call(path, method="GET", body=None, expected=200):
    data = json.dumps(body).encode() if body is not None else None
    req = Request(base + path, data, {"Content-Type": "application/json"}, method=method)
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as exc:
        response = exc
    with response:
        raw = response.read()
        print(method, path, response.status, flush=True)
        assert response.status == expected, raw
        if expected < 400:
            return json.loads(raw)

@contextmanager
def running(folder):
    proc = subprocess.Popen(["java", "-jar", str(jar), f"--server.port={port}",
                             "--server.address=127.0.0.1", "--spring.datasource.url=jdbc:h2:file:./check",
                             "--spring.datasource.username=sa", "--spring.datasource.password="], cwd=folder)
    try:
        for _ in range(90):
            if proc.poll() is not None:
                raise RuntimeError("Server stopped")
            try:
                with urlopen(base + "profiles", timeout=2):
                    break
            except OSError:
                time.sleep(1)
        else:
            raise TimeoutError("Startup")
        yield
    finally:
        if proc.poll() is None:
            proc.terminate()
            proc.wait(timeout=30)

with tempfile.TemporaryDirectory() as folder:
    with running(folder):
        assert call("profiles") == [] and call("listings") == []
        desk = dict(deskName="Media Lab Lending Desk", email="media-desk@example.test",
                    equipmentSummary="Camera and audio equipment", tags=["media"])
        profile = call("profiles", "POST", desk, 201)
        owner = profile["id"]
        assert profile == dict(desk, id=owner)
        item = dict(assetName="Camera CAM-014", description="Mirrorless camera kit with battery and bag",
                    tags=["camera"], ownerId=owner)
        camera = call("listings", "POST", item, 201)
        assert camera == dict(item, id=camera["id"])
        by_owner = "listings/by-owner/"
        assert call(by_owner + str(owner)) == [camera]
        call(by_owner + "99999", expected=404)
        call("profiles", "POST", dict(desk, email=desk["email"].upper()), 409)
        call("profiles", "POST", dict(desk, email="invalid"), 400)
        call("listings", "POST", dict(item, ownerId=99999), 404)
        call("listings", "POST", dict(item, ownerId=0), 400)
        saved = {}
        for route, initial, tag, replacement, patch in [
            ("profiles", profile, "MeDiA", dict(desk, deskName="Studio", tags=["Video", "video"]),
             dict(equipmentSummary="Updated summary")),
            ("listings", camera, "CaMeRa", dict(item, assetName="Camera 2", tags=["Video", "video"]),
             dict(description="Kit with tripod"))]:
            path = f"{route}/{initial['id']}"
            assert call(route) == [initial]
            assert call(path) == initial
            assert call(route + "/search?tag=" + tag) == [initial]
            assert call(route + "/search?tag=" + tag[:3]) == []
            call(route + "/search?tag=%20", expected=400)
            call(route + "/99999", expected=404)
            call(path, "PUT", patch, 400)
            call(path, "PATCH", {"tags": []}, 400)
            call(path, "PATCH", {"id": 57}, 400)
            full = call(path, "PUT", replacement)
            assert full == dict(replacement, id=initial["id"], tags=["video"])
            updated = call(path, "PATCH", patch)
            assert updated == dict(full, **patch)
            assert call(path, "PATCH", {"tags": None}) == updated
            assert call(route + "/search?tag=VIDEO") == [updated]
            assert call(route + "/search?tag=" + tag) == []
            saved[path] = updated
        other = call("profiles", "POST", dict(desk, email="other@example.test"), 201)
        assert call(by_owner + str(other["id"])) == []
        call(f"profiles/{owner}", "PATCH", {"email": other["email"].upper()}, 409)
        path = f"listings/{camera['id']}"
        call(path, "PATCH", {"ownerId": 99999}, 404)
        moved = call(path, "PATCH", {"ownerId": other["id"]})
        assert moved == dict(saved[path], ownerId=other["id"])
        saved[path] = moved
        assert call(by_owner + str(owner)) == []
        assert call(by_owner + str(other["id"])) == [moved]
    with running(folder):
        for path, expected in saved.items():
            assert call(path) == expected
    print("All Lab 02 endpoint and restart checks passed.")
