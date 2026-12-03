const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const validate = require('../../middlewares/validate.middleware');
const hewanVal = require('../../validations/hewan.validation');

// Semua endpoint CRUDS hewan hanya dapat diakses dengan JWT yang valid
router.use(authMiddleware);

router.get('/', hewanController.getMany);                                            // Read (list + search)
router.get('/:id', hewanVal.idParam, validate, hewanController.getOne);              // Read (detail)
router.post('/', hewanVal.createHewan, validate, hewanController.create);            // Create
router.put('/:id', hewanVal.updateHewan, validate, hewanController.update);          // Update
router.delete('/:id', hewanVal.idParam, validate, hewanController.remove);           // Delete

module.exports = router;
