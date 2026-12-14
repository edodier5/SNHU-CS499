const User = require('./user');
const Inventory = require('./inventory');
const Item = require('./item');
const Event = require('./event');
const InventoryOwnership = require('./inventoryownership');
const Friendship = require('./friendship');

// Establish inventoryownership table to track many to many relationship between Users and Inventories
User.belongsToMany(Inventory, {
    through: InventoryOwnership,
    foreignKey: 'userID',
    otherKey: 'inventoryID'
});

Inventory.belongsToMany(User, {
    through: InventoryOwnership,
    foreignKey: 'inventoryID',
    otherKey: 'userID'
});

// Establish relationship between User and InventoryOwnership through userid column of the inventoryownership table - one to many
User.hasMany(InventoryOwnership, {
    foreignKey: 'userID'
});

InventoryOwnership.belongsTo(User, {
    foreignKey: 'userID'
});

// Establish relationship between Inventory and InventoryOwnership through inventoryid column of the inventoryownership table - one to many
Inventory.hasMany(InventoryOwnership, {
    foreignKey: 'inventoryID'
});

InventoryOwnership.belongsTo(Inventory, {
    foreignKey: 'inventoryID'
});

// Establish relationship between User and Inventory through creatorid column of the inventory table - one to many
User.hasMany(Inventory, {
    foreignKey: 'creatorID'
});

Inventory.belongsTo(User, {
    foreignKey: 'creatorID'
});

// Establish relationship between Inventory and Item through inventoryid column of the item table - one to many
Inventory.hasMany(Item, {
    foreignKey: 'inventoryID'
});

Item.belongsTo(Inventory, {
    foreignKey: 'inventoryID'
});

// Establish relationship between Inventory and Event through inventoryid column of the event table - one to many
Inventory.hasMany(Event, {
    foreignKey: 'inventoryID'
});

Event.belongsTo(Inventory, {
    foreignKey: 'inventoryID'
});

// Establish relationship between Item and Event through itemid column of the event table - one to many
Item.hasMany(Event, {
    foreignKey: 'itemID'
});

Event.belongsTo(Item, {
    foreignKey: 'itemID'
});

// Establish relationship between User and Friendship through frienduserid column of the friendship table
User.hasMany(Friendship, {
    foreignKey: 'friendUserID'
});

Friendship.belongsTo(User, {
    foreignKey: 'friendUserID'
});

// Establish relationship between User and Friendship through userid column of the friendship table
User.hasMany(Friendship, {
    foreignKey: 'userID'
});

Friendship.belongsTo(User, {
    foreignKey: 'userID'
});