const { body, param } = require('express-validator');

const idParam = param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka positif');

exports.idParam = [idParam];

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isISO8601({ strict: true }).withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage("Status harus 'tersedia' atau 'terjual'"),
];

exports.updateHewan = [
  idParam,
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga').optional().isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isISO8601({ strict: true }).withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage("Status harus 'tersedia' atau 'terjual'"),
];
