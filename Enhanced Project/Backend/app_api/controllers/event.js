const Inventory = require('../models/inventory');
const InventoryOwnership = require('../models/inventoryownership');
const Event = require('../models/event');

const getUsersEvents = async (req, res) => {
    try {
        const events = await Event.findAll({
            include: [{
                model: Inventory,
                required: true,
                include: [{
                    model: InventoryOwnership,
                    required: true,
                    where: {
                        userID: req.auth.id
                    },
                    attributes: []
                }],
            attributes: []
            }],
            order: [['timestamp', 'DESC']]
        });
        if (!events) {
            return res.status(404).json();
        }
        return res.status(200).json(events);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

// Export method that drive endpoint
module.exports = {
    getUsersEvents
}