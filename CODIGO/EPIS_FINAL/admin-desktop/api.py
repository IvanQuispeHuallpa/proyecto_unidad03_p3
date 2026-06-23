import requests
import json
import urllib.parse

BASE_URL = "https://localhost:8091/api/usuarios"

# ponytail: dev only, disable cert validation
requests.packages.urllib3.disable_warnings()


class UsuariosApi:
    def __init__(self):
        self.session = requests.Session()
        self.session.verify = False

    def authenticate(self, username, password):
        r = self.session.post(f"{BASE_URL}/authenticate",
                              json={"username": username, "password": password},
                              timeout=10)
        if r.status_code == 200:
            return r.json()
        return None

    def list_all(self):
        r = self.session.get(BASE_URL, timeout=10)
        if r.status_code == 200:
            return r.json()
        return []

    def get_by_id(self, user_id):
        r = self.session.get(f"{BASE_URL}/{user_id}", timeout=10)
        if r.status_code == 200:
            return r.json()
        return None

    def create(self, usuario, username, password):
        body = {**usuario, "username": username, "password": password}
        r = self.session.post(BASE_URL, json=body, timeout=10)
        return r.status_code == 201, r.json() if r.status_code == 201 else r.text

    def update(self, user_id, usuario, username, password):
        body = {**usuario, "username": username, "password": password}
        r = self.session.put(f"{BASE_URL}/{user_id}", json=body, timeout=10)
        return r.status_code == 200, r.json() if r.status_code == 200 else r.text

    def delete(self, user_id):
        r = self.session.delete(f"{BASE_URL}/{user_id}", timeout=10)
        return r.status_code == 200, r.text

    def toggle_login(self, user_id):
        r = self.session.put(f"{BASE_URL}/{user_id}/toggle-login", timeout=10)
        return r.status_code == 200

    @property
    def session_cookies(self):
        return self.session.cookies.get_dict()
