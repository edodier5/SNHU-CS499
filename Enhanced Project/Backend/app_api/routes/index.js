const express = require('express');
const router = express.Router();
const jwt = require('jsonwebtoken');

// Importing the controllers that will be routed
const authController = require('../controllers/authentication');
const inventoryController = require('../controllers/inventory');
const itemController = require('../controllers/item');
const eventController = require('../controllers/event');
const friendshipController = require('../controllers/friendship');

// Endpoint used for testing connection from emulated andriod device
router.route('/test').get((req, res) => {
  res.status(200).json({ status: 'successful' });
});

// Define route for registration endpoint
router.route('/register').post(authController.register);

// Define route for login endpoint
router.route('/login').post(authController.login);

//Define route for profile endpoint
router.route('/profile').get(authenticateJWT, authController.getUserAccount);

// Define route for notifications endpoint
router.route('/notifications')
.get(authenticateJWT, authController.getNotifications)
.put(authenticateJWT, authController.updateNotifications);

// Define route for events endpoint
router.route('/events')
.get(authenticateJWT, eventController.getUsersEvents);

// Define routes for inventory endpoint
router.route('/inventories')
.get(authenticateJWT, inventoryController.getUsersInventories)
.post(authenticateJWT, inventoryController.addInventory);

router.route('/inventories/:inventoryID')
.get(authenticateJWT, inventoryController.getInventory)
.put(authenticateJWT, inventoryController.updateInventory)
.delete(authenticateJWT, inventoryController.removeInventory);

// Define routes for users of inventory endpoint
router.route('/inventories/:inventoryID/users')
.get(authenticateJWT, inventoryController.getUsersOfInventory)
.post(authenticateJWT, inventoryController.addUserToInventory);
router.route('/inventories/:inventoryID/users/:username')
.delete(authenticateJWT, inventoryController.removeUserFromInventory);
router.route('/inventories/:inventoryID/users/count')
.get(authenticateJWT, inventoryController.getUsersOfInventoryCount);

// Define routes for items of inventory endpoint
router.route('/inventories/:inventoryID/items')
.get(authenticateJWT, itemController.getInventoryItems);
router.route('/inventories/:inventoryID/items/count')
.get(authenticateJWT, itemController.getInventoryItemsCount);

// Define routes for item endpoint
router.route('/items')
.post(authenticateJWT, itemController.addItem);
router.route('/items/:itemID')
.get(authenticateJWT, itemController.getItem)
.put(authenticateJWT, itemController.updateItemQuantity)
.delete(authenticateJWT, itemController.removeItem);

// Define routes for friends endpoint
router.route('/friends')
.get(authenticateJWT, friendshipController.getUsersFriends)
.post(authenticateJWT, friendshipController.addFriend);
router.route('/friends/:username')
.get(authenticateJWT, friendshipController.getFriend)
.delete(authenticateJWT, friendshipController.removeFriend);


// Method to authenticate our JWT
function authenticateJWT(req, res, next) {
    const authHeader = req.headers['authorization'];
    if(authHeader == null){
        return res.sendStatus(401);
    }

    let headers = authHeader.split(' ');
    if(headers.length < 1){
        return res.sendStatus(501);
    }
    const token = authHeader.split(' ')[1];
    if(token == null){
        return res.sendStatus(401);
    }
    const verified = jwt.verify(token, process.env.JWT_SECRET, (err, verified) => {
        if(err){
            return res.sendStatus(401).json('Token Validation Error! Please login again.');
        }
        req.auth = verified;
    });
    next();
}

module.exports = router;