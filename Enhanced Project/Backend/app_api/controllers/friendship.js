const { Op } = require('sequelize');
const Friendship = require('../models/friendship');
const User = require('../models/user');

const addFriend = async (req, res) => {
    try {
        const user = await User.findOne({
            where: {
                username: req.body.username
            },
            attributes: ['id']
        });
        if (!user) {
            return res.status(404).json();
        }

        const existing = await Friendship.findOne({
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
        if (existing || (req.auth.id == user.id)) {
            return res.status(400).json();
        }
        const friendship = await Friendship.create({
            userID: req.auth.id,
            friendUserID: user.id
        });

        return res.status(201).json();
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const removeFriend = async (req, res) => {
    try {
        const user = await User.findOne({
            where: {
                username: req.params.username
            },
            attributes: ['id']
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
        await friendship.destroy();
        return res.status(200).json();
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getFriend = async (req, res) => {
    try {
        const user = await User.findOne({
            where: {
                username: req.params.username
            },
            attributes: [
                'username',
                'name'
            ]
        });
        if (!user) {
            return res.status(404).json();
        }
        return res.status(200).json(user);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getUsersFriends = async (req, res) => {
    try {
        const tempList = [];
        const friendships = await Friendship.findAll({
            where: {
                [Op.or]: [
                    {userID: req.auth.id},
                    {friendUserID: req.auth.id}
                ]
            }
        });
        for (const friendship of friendships) {
            if (friendship.userID == req.auth.id){
                tempList.push(friendship.friendUserID);
            } else {
                tempList.push(friendship.userID);
            }
        }
        const friends = await User.findAll({
            where: {
                id: {
                    [Op.in]: tempList
                }
            },
            attributes: [
                'username',
                'name'
            ]
        });
        return res.status(200).json(friends);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

// Export methods that drive endpoints
module.exports = {
    addFriend,
    removeFriend,
    getFriend,
    getUsersFriends
}