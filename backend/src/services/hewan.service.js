const { Op } = require('sequelize');
const { db } = require('../models');

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(payload, { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  // Search (?q=nama/jenis) dan filter (?status=tersedia|terjual)
  static async getAll({ q, status } = {}) {
    const where = {};
    if (q) {
      where[Op.or] = [
        { nama: { [Op.like]: `%${q}%` } },
        { jenis: { [Op.like]: `%${q}%` } },
      ];
    }
    if (status) where.status = status;

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      const err = new Error('Hewan tidak ditemukan');
      err.status = 404;
      throw err;
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(payload, { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;