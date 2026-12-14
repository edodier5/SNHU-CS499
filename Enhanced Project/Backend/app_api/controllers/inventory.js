const { Op } = require('sequelize');
const Inventory = require('../models/inventory');
const InventoryOwnership = require('../models/inventoryownership');
const Event = require('../models/event');
const User = require('../models/user');
const Friendship = require('../models/friendship')

const addInventory = async (req, res) => {
    try {
        const inventory = await Inventory.create({
            name: req.body.name,
            location: req.body.location,
            creatorID: req.auth.id,
            description: req.body.description,
            lastEvent: new Date()
        });
        await InventoryOwnership.create({
            userID: req.auth.id,
            inventoryID: inventory.id
        });
        await Event.create({
            inventoryID: inventory.id,
            itemID: null,
            event: 'New Inventory: ' + inventory.name,
            timestamp: new Date()
        });

        return res.status(201).json(inventory.id);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const removeInventory = async (req, res) => {
    try {
        const inventory = await Inventory.findByPk(req.params.inventoryID);
        if (!inventory) {
            return res.status(400).json();
        }

        // if user is not owner of inventory, remove their individual access
        if (req.auth.id !== inventory.creatorID){
            const validItem = await InventoryOwnership.findOne({
                where:{
                    userID: req.auth.id, 
                    inventoryID: inventory.id
                }});
            if (!validItem){
                return res.status(401).json();
            }
            await validItem.destroy();
        } else { // As creator of inventory, delete the inventory
            await inventory.destroy();
        }
        return res.status(200).json();

    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

// Need to fix CreatorID
const getInventory = async (req, res) => {
    try {
        const inventory = await Inventory.findOne({
            where: {
                id: req.params.inventoryID
            },
            include: [{
                model: InventoryOwnership,
                where: {
                    userID: req.auth.id
                },
                attributes: []
            }]
        });
        if (!inventory) {
            return res.status(404).json();
        }
        const user = await User.findByPk(inventory.creatorID);
        const responseData = inventory.toJSON();
        responseData.creatorID = user.username;
        return res.status(200).json(responseData);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const updateInventory = async (req, res)=> {
    try {
        const inventory = await Inventory.findOne({
            where: {
                id: req.params.inventoryID
            },
            include: [{
                model: InventoryOwnership,
                where: {
                    userID: req.auth.id
                },
                attributes: []
            }]
        });
        if (!inventory) {
            return res.status(404).json();
        }
        inventory.set({
            name: req.body.name,
            location: req.body.location,
            description: req.body.description,
            lastEvent: new Date()
        });
        await inventory.save();
        return res.status(200).json(inventory.id);
    } catch (error) {
        return res.status(500).json({message: error.message})
    }
}

const getUsersInventories = async (req, res) => {
    try {
        const inventories = await Inventory.findAll({
            include: [{
                model: InventoryOwnership,
                where: {
                    userID: req.auth.id
                },
                attributes: []
            }],
        });
        return res.status(200).json(inventories);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const addUserToInventory = async (req, res) => {
    try {
        const inventory = await Inventory.findOne({
            where: {
                id: req.params.inventoryID
            },
            include: [{
                model: InventoryOwnership,
                where: {
                    userID: req.auth.id
                },
                attributes: []
            }]
        });
        if (!inventory) {
            return res.status(404).json();
        }
        const user = await User.findOne({
            where: {
                username: req.body.username
            },
            attributes: [
                'id'
            ]
        });
        if (!user) {
            return res.status(404).json();
        }
        const friendship = await Friendship.findOne({
            where: {
                [Op.or]: [
                    {
                        userID: req.auth.id,
                        friendUserID: user.id
                    },
                    {
                        userID: user.id,
                        friendUserID: req.auth.id
                    },
                ]
            },
        });
        if (!friendship) {
            return res.status(403).json();
        }
        const inventoryownership = await InventoryOwnership.findOrCreate({
            where: {
                userID: user.id,
                inventoryID: inventory.id
            },
            defaults: {
                userID: user.id,
                inventoryID: inventory.id
            }
        });
        return res.status(201).json();
    } catch (error) {
        console.log(error.message)
        return res.status(500).json({message: error.message});
    }
};

const removeUserFromInventory = async (req, res) => {
    try {
        const inventory = await Inventory.findOne({
            where: {
                id: req.params.inventoryID,
                creatorID: req.auth.id
            }
        });
        if (!inventory) {
            return res.status(404).json();
        }
        const user = await User.findOne({
            where: {
                username: req.params.username
            },
            attributes: [
                'id'
            ]
        });
        if (req.auth.id == user.id){
            return res.status(418).json();
        }
        if (!user) {
            return res.status(400).json();
        }
        const inventoryownership = await InventoryOwnership.findOne({
            where: {
                inventoryID: inventory.id,
                userID: user.id
            }
        });
        if (!inventory) {
            return res.status(400).json();
        }
        await inventoryownership.destroy();

        return res.status(200).json();
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getUsersOfInventory = async (req, res) => {
    try {
        
        const inventory = await Inventory.findOne({
            where: {
                id: req.params.inventoryID
            },
            include: [{
                model: InventoryOwnership,
                where: {
                    userID: req.auth.id
                },
                attributes: []
            }]
        });
        if (!inventory) {
            return res.status(404).json();
        }
        const users = await User.findAll({
            include: [{
                model: InventoryOwnership,
                where: {
                    inventoryID: inventory.id
                },
                attributes: []
            }],
            attributes: [
                'username',
                'name'
            ]
        });

        return res.status(200).json(users);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getUsersOfInventoryCount = async (req, res) => {
    try {
        const userCount = await User.count({
            include: [{
                model: Inventory,
                required: true,
                where: {
                    id: req.params.inventoryID
                },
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
        if (!userCount) {
            return res.status(404).json();
        }
        return res.status(200).json({'count': userCount});
    } catch (error) {
        return res.status(500).json({message: error.message})
    }
};

// Export methods that drive endpoints
module.exports = {
    addInventory,
    removeInventory,
    getInventory,
    updateInventory,
    getUsersInventories,
    addUserToInventory,
    removeUserFromInventory,
    getUsersOfInventory,
    getUsersOfInventoryCount
}