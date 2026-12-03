// 404 untuk route yang tidak ada
exports.notFound = (req, res) => {
  res.status(404).json({ success: false, message: `Route ${req.method} ${req.originalUrl} tidak ditemukan` });
};

// Global error handler (JSON malformed, error Sequelize, error tak terduga)
// eslint-disable-next-line no-unused-vars
exports.errorHandler = (err, req, res, next) => {
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Format JSON tidak valid' });
  }
  if (err.name === 'SequelizeUniqueConstraintError') {
    return res.status(409).json({ success: false, message: 'Data sudah ada (duplikat)' });
  }
  if (err.name === 'SequelizeValidationError') {
    return res.status(400).json({ success: false, message: err.errors.map((e) => e.message).join(', ') });
  }
  console.error(err);
  res.status(err.status || 500).json({ success: false, message: err.message || 'Terjadi kesalahan pada server' });
};
