# TernakKU — RESTful API (Node.js + Express + Sequelize + MySQL)

## Menjalankan
```bash
npm install
cp .env.example .env     # sesuaikan DB_* dan JWT_SECRET
# buat database kosong bernama "ternak" di MySQL, tabel dibuat otomatis oleh sequelize.sync()
npm run dev              # atau: npm start
```
Cek: `GET http://localhost:3000/health`

## Database (model Sequelize)
- **Accounts** — `id (UUID)`, `username`, `email`, `password (bcrypt)`
- **Hewans** — `id`, `nama`, `jenis`, `tanggal_lahir`, `harga`, `status (tersedia|terjual)`

## Endpoint (`/api/v1`)
| Method | Path | Auth | Keterangan |
|---|---|---|---|
| POST | `/auth/register` | – | username, email, password (min. 8) |
| POST | `/auth/login` | – | mengembalikan `token` JWT (1 hari) |
| GET | `/hewan?q=&status=` | JWT | list + search + filter |
| GET | `/hewan/:id` | JWT | detail |
| POST | `/hewan` | JWT | tambah |
| PUT | `/hewan/:id` | JWT | ubah |
| DELETE | `/hewan/:id` | JWT | hapus |

Header: `Authorization: Bearer <token>`

## Keamanan & error handling
- 2 layer: **authentication** (login + bcrypt) dan **authorization** (middleware JWT → 401 tanpa token, 403 token invalid/kadaluarsa).
- Validasi input dengan `express-validator` (auth & hewan), 404 handler, global error handler (JSON rusak, error Sequelize, dll.).
