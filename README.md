# Smart Expense Tracker 🚀

A comprehensive personal and family finance management application with intelligent expense tracking, budget management, and group expense settlement.

## 🎯 Features

### Core Functionality
- **Expense Tracking**: Log daily expenses and incomes with categories
- **Budget Management**: Set monthly/weekly budgets with smart alerts
- **Category Analytics**: Visual insights into spending patterns
- **Group Expenses**: Share and settle family/group expenses fairly
- **Smart Search**: Trie-based auto-suggest for expense names and categories
- **Data Export**: Generate CSV/PDF reports for financial analysis

### DSA Implementations
- **Trie Data Structure**: Fast expense search with auto-suggestions
- **HashMap**: O(1) category tracking and expense lookups
- **Prefix Sum**: Efficient cumulative expense calculations
- **Max Heap**: Quick top spending categories retrieval
- **Graph + Greedy Algorithm**: Optimal family expense settlement

## 🏗️ Architecture

```
smart-expense-tracker/
├── frontend/                 # React.js application
│   ├── src/
│   │   ├── components/       # Reusable UI components
│   │   ├── pages/           # Application pages
│   │   ├── hooks/           # Custom React hooks
│   │   ├── utils/           # Utility functions & DSA implementations
│   │   └── services/        # API service layer
├── backend/                  # Spring Boot application
│   ├── src/main/java/
│   │   ├── controller/      # REST API controllers
│   │   ├── service/         # Business logic & DSA algorithms
│   │   ├── repository/      # Data access layer
│   │   ├── model/           # Entity models
│   │   └── config/          # Configuration classes
└── database/                # Database schema and migrations
```

## 🚀 Quick Start

### Prerequisites
- Node.js (v16+)
- Java 17+
- MySQL 8.0+
- Maven

### Backend Setup
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### Frontend Setup
```bash
cd frontend
npm install
npm start
```

### Database Setup
```bash
# Create database
mysql -u root -p
CREATE DATABASE expense_tracker;
USE expense_tracker;

# Run schema.sql from database/ folder
```

## 🔧 Tech Stack

- **Frontend**: React.js, TailwindCSS, Chart.js, Axios
- **Backend**: Spring Boot, Spring Security, JWT
- **Database**: MySQL
- **DSA**: Trie, HashMap, Prefix Sum, Max Heap, Graph Algorithms

## 📊 Key Algorithms

### 1. Trie for Smart Search
- Auto-suggest expense names and categories
- O(k) search complexity where k is search term length

### 2. HashMap for Category Tracking
- O(1) category expense lookups
- Efficient monthly summaries and analytics

### 3. Prefix Sum for Budget Tracking
- O(1) cumulative expense calculations
- Real-time budget limit checking

### 4. Max Heap for Top Categories
- O(log n) insertion, O(1) max retrieval
- Quick top spending categories display

### 5. Graph + Greedy for Settlement
- Minimize transactions in group expense settlement
- Optimal debt resolution algorithm

## 📱 Screenshots

*[Screenshots will be added after implementation]*

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.
