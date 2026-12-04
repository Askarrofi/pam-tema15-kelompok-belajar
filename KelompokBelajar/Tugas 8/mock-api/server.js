/*
 * Mock REST API Kelompok Belajar.
 *
 * Jalankan dari root proyek Tugas 8:
 *   node mock-api/server.js
 *
 * Endpoint:
 *   GET  /kelompok
 *   GET  /kelompok/:id
 *   POST /kelompok
 *
 * Data disimpan di memori, jadi POST akan kembali ke data awal setiap server
 * dijalankan ulang. Gunakan DELAY_MS untuk memperlambat respons saat menguji
 * keadaan Memuat, misalnya:
 *   $env:DELAY_MS=2000; node mock-api/server.js
 */
const http = require("http");
const fs = require("fs");
const path = require("path");

const PORT = Number(process.env.PORT || 8787);
const DELAY_MS = Number(process.env.DELAY_MS || 0);
const BERKAS_DATA = path.join(__dirname, "data", "kelompok.json");

let kelompok = JSON.parse(fs.readFileSync(BERKAS_DATA, "utf8"));
let idBerikutnya = Math.max(0, ...kelompok.map((item) => item.id)) + 1;

function kirimJson(res, status, body) {
    const teks = JSON.stringify(body);
    res.writeHead(status, {
        "Content-Type": "application/json; charset=utf-8",
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type"
    });
    res.end(teks);
}

function bacaBody(req) {
    return new Promise((resolve, reject) => {
        let data = "";
        req.on("data", (potongan) => {
            data += potongan;
            if (data.length > 1_000_000) {
                reject(new Error("Body terlalu besar"));
                req.destroy();
            }
        });
        req.on("end", () => {
            try {
                resolve(data ? JSON.parse(data) : {});
            } catch (error) {
                reject(error);
            }
        });
        req.on("error", reject);
    });
}

function tunggu(ms) {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

const server = http.createServer(async (req, res) => {
    const alamat = new URL(req.url, `http://${req.headers.host || "localhost"}`);
    const bagian = alamat.pathname.split("/").filter(Boolean);
    console.log(`${new Date().toISOString()} ${req.method} ${alamat.pathname}`);

    if (req.method === "OPTIONS") {
        res.writeHead(204, {
            "Access-Control-Allow-Origin": "*",
            "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
            "Access-Control-Allow-Headers": "Content-Type"
        });
        res.end();
        return;
    }

    if (DELAY_MS > 0) await tunggu(DELAY_MS);

    if (req.method === "GET" && bagian.length === 1 && bagian[0] === "kelompok") {
        kirimJson(res, 200, kelompok);
        return;
    }

    if (req.method === "GET" && bagian.length === 2 && bagian[0] === "kelompok") {
        const id = Number(bagian[1]);
        const hasil = kelompok.find((item) => item.id === id);
        if (!hasil) {
            kirimJson(res, 404, { pesan: "Kelompok tidak ditemukan" });
        } else {
            kirimJson(res, 200, hasil);
        }
        return;
    }

    if (req.method === "POST" && bagian.length === 1 && bagian[0] === "kelompok") {
        let body;
        try {
            body = await bacaBody(req);
        } catch (error) {
            kirimJson(res, 400, { pesan: "Body JSON tidak valid" });
            return;
        }

        if (!body.nama || !body.lokasi || !body.kodeMatakuliah) {
            kirimJson(res, 400, {
                pesan: "nama, lokasi, dan kodeMatakuliah wajib diisi"
            });
            return;
        }

        const baru = {
            id: idBerikutnya++,
            nama: String(body.nama),
            kodeMatakuliah: String(body.kodeMatakuliah),
            namaMatakuliah: String(body.namaMatakuliah || ""),
            sks: Number(body.sks || 0),
            lokasi: String(body.lokasi),
            tautanGrup: body.tautanGrup ? String(body.tautanGrup) : null,
            status: String(body.status || "Dibuka"),
            pertemuanKe: body.pertemuanKe ?? null,
            ringkasan: body.ringkasan ?? null
        };
        kelompok.push(baru);
        kirimJson(res, 201, baru);
        return;
    }

    kirimJson(res, 404, { pesan: "Endpoint tidak ditemukan" });
});

server.listen(PORT, "0.0.0.0", () => {
    console.log(`Mock API kelompok berjalan di http://localhost:${PORT}`);
    console.log(`Jeda respons: ${DELAY_MS} ms`);
});
