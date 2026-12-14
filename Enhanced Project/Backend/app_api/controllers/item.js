const Item = require('../models/item');
const Inventory = require('../models/inventory');
const InventoryOwnership = require('../models/inventoryownership');
const Event = require('../models/event');

const addItem = async (req, res) => {
    try {
        const validItem = await InventoryOwnership.findOne({
                where:{
                    userID: req.auth.id, 
                    inventoryID: req.body.inventoryID
                }});
        if (!validItem){
            return res.status(403).json();
        }
        const item = await Item.create({
            inventoryID: req.body.inventoryID,
            itemName: req.body.itemName,
            quantity: req.body.quantity,
            description: req.body.description,
            price: req.body.price
        });
        
        await Event.create({
            inventoryID: req.body.inventoryID,
            itemID: item.id,
            event: 'New Item: ' + item.itemName,
            timestamp: new Date()
        });

        return res.status(201).json(item.id);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const removeItem = async (req, res) => {
    try {
        const item = await Item.findOne({
            where: {
                id: req.params.itemID
            },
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
            },]
        });
        if (!item) {
            return res.status(404).json();
        }

        await item.destroy();
        return res.status(200).json();

    } catch (error) {
        return res.status(500).json({message: error.message})
    }
};

const getItem = async (req, res) => {
    try {
        const item = await Item.findOne({
            where: {
                id: req.params.itemID
            },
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
            }]
        });
        if (!item) {
            return res.status(404).json();
        }
        return res.status(200).json(item);
    } catch (error) {
        return res.status(500).json({message: error.message})
    }
};

const getInventoryItems = async (req, res) => {
    try {
        const items = await Item.findAll({
            where: {
                inventoryID: req.params.inventoryID
            },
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
            }]
        });
        if (!items.length) {
            return res.status(403).json();
        }
        return res.status(200).json(items);
    } catch (error) {
        return res.status(500).json({message: error.message})
    }
};

const getInventoryItemsCount = async (req, res) => {
    try {
        const itemCount = await Item.count({
            where: {
                inventoryID: req.params.inventoryID
            },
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
            }]
        });
        if (!itemCount) {
            return res.status(403).json();
        }
        return res.status(200).json({'count': itemCount});
    } catch (error) {
        return res.status(500).json({message: error.message})
    }
};

const updateItemQuantity = async (req, res) => {
    try {
        const item = await Item.findOne({
            where: {
                id: req.params.itemID
            },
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
            }]
        });
        if (!item){
            return res.status(404).json();
        }
        item.set({
            quantity: req.body.quantity,
        });
        await item.save();
        if (req.body.quantity == 0){
            await Event.create({
                inventoryID: item.inventoryID,
                itemID: item.id,
                event: item.itemName +' quantity at zero',
                timestamp: new Date()
        });
        }
        return res.status(201).json();
    } catch (error) {
        console.log(req.body);
        console.log(error.message);
        return res.status(500).json({message: error.message});
    }
};

// Export methods that drive endpoints
module.exports = {
    addItem,
    removeItem,
    getItem,
    getInventoryItems,
    getInventoryItemsCount,
    updateItemQuantity
}