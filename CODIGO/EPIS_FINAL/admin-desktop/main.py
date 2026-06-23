import tkinter as tk
from tkinter import ttk, messagebox, simpledialog
from api import UsuariosApi

ROLES = ["ALUMNO", "DOCENTE", "TUTOR", "ADMIN"]


class LoginWindow:
    def __init__(self):
        self.api = UsuariosApi()
        self.win = tk.Tk()
        self.win.title("EPIS Admin — Login")
        self.win.geometry("400x250")
        self.win.resizable(False, False)
        tk.Label(self.win, text="EPIS — Administracion de Usuarios",
                 font=("Arial", 14, "bold")).pack(pady=15)
        f = ttk.Frame(self.win, padding=20)
        f.pack(fill="both", expand=True)
        ttk.Label(f, text="Usuario:").grid(row=0, column=0, sticky="e", pady=5)
        self.user_entry = ttk.Entry(f, width=30)
        self.user_entry.grid(row=0, column=1, pady=5)
        self.user_entry.insert(0, "admin@virtual.upt.pe")
        ttk.Label(f, text="Contrasena:").grid(row=1, column=0, sticky="e", pady=5)
        self.pass_entry = ttk.Entry(f, show="*", width=30)
        self.pass_entry.grid(row=1, column=1, pady=5)
        self.pass_entry.insert(0, "123456")
        ttk.Button(f, text="Ingresar", command=self.login).grid(row=2, column=1, pady=15, sticky="e")
        self.win.bind("<Return>", lambda e: self.login())

    def login(self):
        u = self.user_entry.get().strip()
        p = self.pass_entry.get()
        if not u or not p:
            messagebox.showerror("Error", "Ingrese usuario y contrasena")
            return
        user = self.api.authenticate(u, p)
        if user:
            self.win.destroy()
            Dashboard(self.api, user)
        else:
            messagebox.showerror("Error", "Credenciales invalidas")

    def run(self):
        self.win.mainloop()


class Dashboard:
    def __init__(self, api, current_user):
        self.api = api
        self.current_user = current_user
        self.win = tk.Tk()
        self.win.title(f"EPIS Admin — {current_user.get('nombre', '')} {current_user.get('apellidos', '')}")
        self.win.geometry("1100x600")
        self.win.minsize(800, 400)
        self._build_ui()
        self._load()
        self.win.mainloop()

    def _build_ui(self):
        top = ttk.Frame(self.win)
        top.pack(fill="x", padx=10, pady=5)
        ttk.Label(top, text="Gestion de Usuarios", font=("Arial", 16, "bold")).pack(side="left")
        ttk.Button(top, text="Salir", command=self.win.destroy).pack(side="right")
        toolbar = ttk.Frame(self.win)
        toolbar.pack(fill="x", padx=10)
        ttk.Button(toolbar, text="Nuevo", command=self._new).pack(side="left", padx=2)
        ttk.Button(toolbar, text="Editar", command=self._edit).pack(side="left", padx=2)
        ttk.Button(toolbar, text="Eliminar", command=self._delete).pack(side="left", padx=2)
        ttk.Button(toolbar, text="Activar/Desactivar", command=self._toggle).pack(side="left", padx=2)
        ttk.Button(toolbar, text="Refrescar", command=self._load).pack(side="left", padx=2)
        f = ttk.Frame(self.win)
        f.pack(fill="both", expand=True, padx=10, pady=5)
        cols = ("id", "nombre", "apellidos", "email", "rol", "dni", "telefono", "codigo", "activo")
        self.tree = ttk.Treeview(f, columns=cols, show="headings", selectmode="browse")
        headings = {"id": "ID", "nombre": "Nombres", "apellidos": "Apellidos",
                     "email": "Email", "rol": "Rol", "dni": "DNI",
                     "telefono": "Telefono", "codigo": "Cod. Alumno", "activo": "Activo"}
        for c in cols:
            self.tree.heading(c, text=headings[c])
            self.tree.column(c, width=80)
        self.tree.column("nombre", width=140)
        self.tree.column("apellidos", width=140)
        self.tree.column("email", width=200)
        self.tree.column("id", width=40)
        scroll = ttk.Scrollbar(f, orient="vertical", command=self.tree.yview)
        self.tree.configure(yscrollcommand=scroll.set)
        self.tree.pack(side="left", fill="both", expand=True)
        scroll.pack(side="right", fill="y")
        self.tree.bind("<Double-1>", lambda e: self._edit())

    def _load(self):
        for row in self.tree.get_children():
            self.tree.delete(row)
        users = self.api.list_all()
        for u in users:
            login = u.get("login") or {}
            activo = "Si" if login.get("activo") is not False else "No"
            self.tree.insert("", "end", values=(
                u.get("id"), u.get("nombre"), u.get("apellidos"),
                u.get("email"), u.get("rolEtiqueta"), u.get("documento"),
                u.get("telefono"), u.get("codigoAlumno") or "", activo
            ))

    def _selected(self):
        sel = self.tree.selection()
        if not sel:
            messagebox.showinfo("Info", "Seleccione un usuario")
            return None
        vals = self.tree.item(sel[0], "values")
        return int(vals[0])

    def _new(self):
        d = UserForm(self.win, "Nuevo Usuario", None)
        if d.result:
            ok, resp = self.api.create(d.result["usuario"], d.result["username"], d.result["password"])
            if ok:
                self._load()
            else:
                messagebox.showerror("Error", str(resp))

    def _edit(self):
        uid = self._selected()
        if not uid:
            return
        user = self.api.get_by_id(uid)
        if not user:
            messagebox.showerror("Error", "Usuario no encontrado")
            return
        d = UserForm(self.win, "Editar Usuario", user)
        if d.result:
            ok, resp = self.api.update(uid, d.result["usuario"], d.result["username"], d.result["password"])
            if ok:
                self._load()
            else:
                messagebox.showerror("Error", str(resp))

    def _delete(self):
        uid = self._selected()
        if not uid:
            return
        if messagebox.askyesno("Confirmar", "Eliminar usuario seleccionado?"):
            ok, msg = self.api.delete(uid)
            if ok:
                self._load()
            else:
                messagebox.showerror("Error", msg)

    def _toggle(self):
        uid = self._selected()
        if not uid:
            return
        if self.api.toggle_login(uid):
            self._load()
        else:
            messagebox.showerror("Error", "No se pudo cambiar el estado")


class UserForm:
    def __init__(self, parent, title, user):
        self.result = None
        self.win = tk.Toplevel(parent)
        self.win.title(title)
        self.win.geometry("500x480")
        self.win.resizable(False, False)
        self.win.grab_set()
        f = ttk.Frame(self.win, padding=20)
        f.pack(fill="both", expand=True)
        row = 0
        self.entries = {}
        fields = [
            ("nombre", "Nombres:", user.get("nombre") if user else ""),
            ("apellidos", "Apellidos:", user.get("apellidos") if user else ""),
            ("documento", "DNI (8 digitos):", user.get("documento") if user else ""),
            ("telefono", "Telefono (9 digitos):", user.get("telefono") if user else ""),
            ("email", "Email (@virtual.upt.pe):", user.get("email") if user else ""),
            ("codigoAlumno", "Codigo Alumno (10 dig.):", user.get("codigoAlumno") if user else ""),
        ]
        for key, label, val in fields:
            ttk.Label(f, text=label).grid(row=row, column=0, sticky="e", pady=3)
            e = ttk.Entry(f, width=35)
            e.grid(row=row, column=1, pady=3, padx=5)
            e.insert(0, val if val else "")
            self.entries[key] = e
            row += 1
        ttk.Label(f, text="Rol:").grid(row=row, column=0, sticky="e", pady=3)
        self.rol_var = tk.StringVar(value=user.get("tipoUsuario") if user else "ALUMNO")
        ttk.Combobox(f, textvariable=self.rol_var, values=ROLES, state="readonly", width=32).grid(row=row, column=1, pady=3)
        row += 1
        ttk.Separator(f, orient="horizontal").grid(row=row, column=0, columnspan=2, sticky="ew", pady=10)
        row += 1
        ttk.Label(f, text="Username (email):", font=("", 9, "bold")).grid(row=row, column=0, sticky="e", pady=3)
        self.username_entry = ttk.Entry(f, width=35)
        self.username_entry.grid(row=row, column=1, pady=3, padx=5)
        login = user.get("login") if user else None
        self.username_entry.insert(0, login.get("username") if login else "")
        row += 1
        ttk.Label(f, text="Contrasena:", font=("", 9, "bold")).grid(row=row, column=0, sticky="e", pady=3)
        self.pass_entry = ttk.Entry(f, show="*", width=35)
        self.pass_entry.grid(row=row, column=1, pady=3, padx=5)
        if not user:
            self.pass_entry.insert(0, "12345678")
        row += 1
        btn_frame = ttk.Frame(f)
        btn_frame.grid(row=row, column=0, columnspan=2, pady=15)
        ttk.Button(btn_frame, text="Guardar", command=self._save).pack(side="left", padx=5)
        ttk.Button(btn_frame, text="Cancelar", command=self.win.destroy).pack(side="left", padx=5)

    def _save(self):
        data = {k: e.get().strip() for k, e in self.entries.items()}
        rol = self.rol_var.get()
        username = self.username_entry.get().strip()
        password = self.pass_entry.get()
        errors = []
        if len(data["nombre"]) < 2:
            errors.append("Nombre: minimo 2 caracteres")
        if len(data["apellidos"]) < 2:
            errors.append("Apellidos: minimo 2 caracteres")
        if not data["documento"].isdigit() or len(data["documento"]) != 8:
            errors.append("DNI: 8 digitos")
        if not data["telefono"].isdigit() or len(data["telefono"]) != 9:
            errors.append("Telefono: 9 digitos")
        if "@" not in data["email"]:
            errors.append("Email invalido")
        if rol == "ALUMNO" and (not data["codigoAlumno"].isdigit() or len(data["codigoAlumno"]) != 10):
            errors.append("Codigo alumno: 10 digitos")
        if username and "@" not in username:
            errors.append("Username debe ser un email")
        if password and len(password) < 8:
            errors.append("Contrasena: minimo 8 caracteres")
        if errors:
            messagebox.showerror("Validacion", "\n".join(errors))
            return
        self.result = {
            "usuario": {
                "nombre": data["nombre"],
                "apellidos": data["apellidos"],
                "tipoUsuario": rol,
                "codigoAlumno": data["codigoAlumno"] or None,
                "documento": data["documento"],
                "telefono": data["telefono"],
                "email": data["email"],
            },
            "username": username,
            "password": password,
        }
        self.win.destroy()


if __name__ == "__main__":
    LoginWindow().run()
