## Software Engineering and Design Category
##### Based on [Android Mobile Inventory Application](https://github.com/edodier5/SNHU-CS499/tree/main/Original%20Artifacts/CS%20360%20Android%20Inventory%20Application/InventoryApp) - CS-360 Mobile Architecture and Programming // May, 2026
The artifact chosen for the software design and engineering category was an Android mobile application developed using Java. It was originally created during the CS-360 Mobile Architecture and Programming course. During the course we were given multiple options for the type of application we were developing, such as an inventory or event tracking application. However, each still needed to meet similar requirements like utilizing a SQLite database with at least two tables, a login screen, a screen to view a grid of database entries, methods to perform CRUD operations, and a notification system. Part of our task was to design and implement a user interface that supported these. Since I had chosen to create an inventory application, I was required to create a page to view items of an inventory within a grid. At the time I had also decided to expand the Applications UI to include multiple other screens. For instance. I created the inventory fragment as well as an events fragment and a profile fragment which were all housed inside of the main activity of the application. Combining this with additional tables created in the database, I was able to display notifications in a recycler view on the events fragment and allow a user to choose between different inventories on the profile fragments recycler view. 

### Enhancement
By working adjacently on an enhancment to the database used by the application, I was able to implement a friending system, as well as allow inventories to be shared amongst different users on different devices. This enhancement was broken down into three major tasks. First by implementing the neccesary fields and additional junction tables within the new backend database. Then by reconfiguring the Android application to communicate with the Express API within the [DBApiClient](https://github.com/edodier5/SNHU-CS499/blob/main/Enhanced%20Project/Android/app/src/main/java/com/example/inventoryapp/api/DbApiClient.java) class. Finally, finishing by redesigning and creating additional UI pages and elements to support these features. The additional UI pages developed to support the systems included a [friends fragment](https://github.com/edodier5/SNHU-CS499/blob/main/Enhanced%20Project/Android/app/src/main/java/com/example/inventoryapp/fragments/FriendsListFragment.java) and [inventory users fragment](https://github.com/edodier5/SNHU-CS499/blob/main/Enhanced%20Project/Android/app/src/main/java/com/example/inventoryapp/fragments/UsersListFragment.java) that were based of the same xml layout. The [layout](https://github.com/edodier5/SNHU-CS499/blob/main/Enhanced%20Project/Android/app/src/main/res/layout/fragment_friends_list.xml), showcased below, included a popup that allows users to search, add, and remove from a list displayed in a recycler view.
Another enhancement to the inventory application was regarding security principles and best practices. Previously, the application would store raw passwords in the local database. When I revisited the design of the database, this was altered to store a password hash and salt combination. Similarly, to further enhance security of the system, each endpoint of the Express API requires an authorization token. This is used in the express middleware to validate incoming requests as well as by the controllers to identify who has access to specific database operations. 

### Showcase
#### Profile Page And Friends List Page
<img src="assets/images/SoftwareEngineeringAndDesign/Profile/ProfileFragment.png" alt="Profile Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Profile/FriendsList.png" alt="Friends List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Profile/FriendsList2.png" alt="Friends List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Profile/FriendsList3.png" alt="Friends List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Profile/ProfileFragment2.png" alt="Profile Page" width="18%">

#### Inventory Page And Users List Page
<img src="assets/images/SoftwareEngineeringAndDesign/Inventory/InventoryFragment.png" alt="Inventory Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Inventory/InventoryUserList.png" alt="User List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Inventory/InventoryUserList2.png" alt="User List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Inventory/InventoryUserList3.png" alt="User List Page" width="18%">
<img src="assets/images/SoftwareEngineeringAndDesign/Inventory/InventoryFragment2.png" alt="Inventory Page" width="18%">


### [Back to homepage](index.md)
