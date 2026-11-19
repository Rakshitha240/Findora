#  Campus Lost & Found – Smart Item Recovery System

**A Java-based desktop application that helps college students report, search, match, and recover lost belongings within their campus.**


##  Project Overview

Campus Lost & Found is a smart desktop application designed to simplify the process of finding lost belongings within a college campus.

Students often lose personal belongings such as ID cards, wallets, books, keys, water bottles, and electronic devices. Finding these items can be difficult due to the absence of a centralized reporting system.

This application provides a centralized platform where students can report lost and found items, search for belongings, identify possible matches, and submit claim requests.

An administrator can manage reports, verify claims, and update item recovery status.

##  Objectives

- Provide a centralized platform for lost and found items.
- Make it easier for students to report missing belongings.
- Identify possible matches between lost and found reports.
- Simplify the item claiming and recovery process.
- Demonstrate practical implementation of Data Structures using Java.
- Develop an interactive desktop application using Java Swing.

##  Key Features

### Student Module
- Student registration and login.
- Report lost items.
- Report found items.
- Browse all reported items.
- Search items by name, category, and location.
- View possible matching items.
- Submit item claim requests.
- Track claim request status.

### Admin Module
- Admin login.
- View all lost and found reports.
- Manage item records.
- View pending claim requests.
- Approve or reject claims.
- Update item recovery status.
- Undo supported administrative operations.
- View dashboard statistics.

### Smart Matching System
- Compare lost and found item names.
- Match item categories.
- Compare reported locations.
- Consider date proximity.
- Analyze description keywords.
- Display possible matches with a matching score.

##  Data Structures Implementation

One of the main objectives of this project is to implement and practically demonstrate four important data structures.

| Data Structure | Application |
|---|---|
| Stack | Maintain undo history for administrative operations |
| Queue | Manage pending claim requests using FIFO |
| Singly Linked List | Store and manage item records |
| Tree | Organize item categories and subcategories |

### 1. Stack
Used to maintain the history of reversible operations. Administrators can undo supported actions such as accidental item updates or deletions.

### 2. Queue
Used to manage pending claim requests. Requests are processed according to First In First Out (FIFO).

### 3. Singly Linked List
Used to maintain item records dynamically through insertion, deletion, searching, and traversal operations.

### 4. Tree
Used to organize item categories hierarchically.

Example:

```text
All Items
│
├── Electronics
│   ├── Mobile
│   └── Laptop
│
├── Accessories
│   ├── Wallet
│   └── Watch
│
└── Stationery
    ├── Books
    └── Notes
```

##  Technology Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core programming language |
| Java Swing | Graphical User Interface |
| SQLite | Database management |
| JDBC | Database connectivity |
| Maven | Dependency and build management |
| Git | Version control |
| GitHub | Source code hosting |
| VS Code | Development environment |



##  Development Roadmap

The project is being developed in multiple phases.

- [ ] Phase 0 – Project planning and architecture.
- [ ] Phase 1 – Project setup and Java Swing GUI.
- [ ] Phase 2 – Stack, Queue, Linked List and Tree implementation.
- [ ] Phase 3 – SQLite database integration.
- [ ] Phase 4 – Lost and Found item management.
- [ ] Phase 5 – Smart item matching system.
- [ ] Phase 6 – Claim and Admin management.
- [ ] Phase 7 – Integration and testing.
- [ ] Phase 8 – UI improvements and documentation.

##  Security Considerations

- Secure password storage using password hashing.
- Role-based access for students and administrators.
- Input validation for all forms.
- Prepared statements for database operations.
- Verification of claims before item recovery.

##  Learning Outcomes

Through this project, we aim to gain practical experience in:

- Java Object-Oriented Programming.
- Java Swing GUI development.
- Stack, Queue, Linked List and Tree.
- Database connectivity using JDBC.
- SQL and SQLite.
- Modular software development.
- Git and GitHub collaboration.
- Software testing and debugging.

##  Future Enhancements

- Email notifications for possible matches.
- QR-code-based item identification.
- Image-based item matching.
- Campus map integration.
- Mobile application integration.
- Advanced matching algorithms.



