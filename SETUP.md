# Smart Expense Tracker - Setup Guide 🚀

This guide will help you set up and run the Smart Expense Tracker application with all its DSA implementations.

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.6+**
- **Node.js 16+** and **npm**
- **MySQL 8.0+**
- **Git**

## 🏗️ Project Structure

```
smart-expense-tracker/
├── backend/                 # Spring Boot application
│   ├── src/main/java/
│   │   ├── com/expensetracker/
│   │   │   ├── controller/  # REST API controllers
│   │   │   ├── service/     # Business logic & DSA algorithms
│   │   │   ├── repository/  # Data access layer
│   │   │   ├── model/       # Entity models
│   │   │   └── dsa/         # DSA implementations
│   │   └── resources/
│   │       └── application.properties
│   └── pom.xml
├── frontend/                # React.js application
│   ├── src/
│   │   ├── components/      # Reusable UI components
│   │   ├── pages/          # Application pages
│   │   └── App.js
│   ├── package.json
│   └── tailwind.config.js
├── database/                # Database schema
│   └── schema.sql
└── README.md
```

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd smart-expense-tracker
```

### 2. Database Setup

#### Create MySQL Database

```bash
mysql -u root -p
```

```sql
CREATE DATABASE expense_tracker;
USE expense_tracker;
```

#### Run Schema Script

```bash
mysql -u root -p expense_tracker < database/schema.sql
```

#### Update Database Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Update these values according to your MySQL setup
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker
```

### 3. Backend Setup

#### Navigate to Backend Directory

```bash
cd backend
```

#### Build and Run

```bash
# Clean and install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

#### Verify Backend

```bash
curl http://localhost:8080/api/expenses/top-categories
```

### 4. Frontend Setup

#### Navigate to Frontend Directory

```bash
cd frontend
```

#### Install Dependencies

```bash
npm install
```

#### Start Development Server

```bash
npm start
```

The frontend will start on `http://localhost:3000`

## 🔧 DSA Implementations

### 1. Trie Data Structure (Smart Search)

**Location**: `backend/src/main/java/com/expensetracker/dsa/Trie.java`

**Purpose**: Fast expense search with auto-suggestions

**Usage**:
```java
Trie searchTrie = new Trie();
searchTrie.insert("groceries");
searchTrie.insert("grocery shopping");
List<String> suggestions = searchTrie.getSuggestions("gro", 5);
```

**API Endpoint**: `GET /api/expenses/search?query={query}&maxResults={limit}`

### 2. Max Heap (Top Categories)

**Location**: `backend/src/main/java/com/expensetracker/dsa/MaxHeap.java`

**Purpose**: Quick top spending categories retrieval

**Usage**:
```java
MaxHeap<CategoryAmount> topCategoriesHeap = new MaxHeap<>();
topCategoriesHeap.insert(new CategoryAmount("FOOD", 500.0));
List<CategoryAmount> topK = topCategoriesHeap.getTopK(5);
```

**API Endpoint**: `GET /api/expenses/top-categories?limit={k}`

### 3. Graph + Greedy Algorithm (Settlement)

**Location**: `backend/src/main/java/com/expensetracker/dsa/ExpenseSettlementGraph.java`

**Purpose**: Optimal family expense settlement

**Usage**:
```java
ExpenseSettlementGraph settlementGraph = new ExpenseSettlementGraph(memberNames);
settlementGraph.addExpense("John", 100.0, Arrays.asList("John", "Jane", "Bob"));
ExpenseSettlementGraph.SettlementSummary summary = settlementGraph.getSettlementSummary();
```

**API Endpoint**: `GET /api/family-groups/{groupId}/settlement`

### 4. Prefix Sum (Budget Tracking)

**Location**: `backend/src/main/java/com/expensetracker/dsa/PrefixSum.java`

**Purpose**: Efficient cumulative expense calculations

**Usage**:
```java
PrefixSum monthlyExpenses = new PrefixSum();
monthlyExpenses.add(1200.0); // January
monthlyExpenses.add(1900.0); // February
double cumulative = monthlyExpenses.getRangeSum(0, 1); // Jan + Feb
```

**API Endpoint**: `GET /api/expenses/cumulative?startMonth={start}&endMonth={end}`

### 5. HashMap (Category Tracking)

**Location**: `backend/src/main/java/com/expensetracker/service/ExpenseService.java`

**Purpose**: O(1) category expense lookups

**Usage**:
```java
Map<String, BigDecimal> categoryTotals = new HashMap<>();
categoryTotals.merge(category.name(), amount, BigDecimal::add);
```

**API Endpoint**: `GET /api/expenses/category-totals`

## 📊 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Expenses
- `GET /api/expenses/user/{userId}` - Get user expenses
- `POST /api/expenses` - Create expense
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense
- `GET /api/expenses/search` - Smart search (Trie)
- `GET /api/expenses/top-categories` - Top categories (Max Heap)
- `GET /api/expenses/category-totals` - Category totals (HashMap)
- `GET /api/expenses/monthly-trend/{monthIndex}` - Monthly trend (Prefix Sum)

### Family Groups
- `GET /api/family-groups` - Get user's family groups
- `POST /api/family-groups` - Create family group
- `GET /api/family-groups/{id}/settlement` - Calculate settlement (Graph)

## 🧪 Testing DSA Implementations

### 1. Test Trie Search

```bash
# Test smart search
curl "http://localhost:8080/api/expenses/search?query=gro&maxResults=5"
```

### 2. Test Max Heap

```bash
# Test top categories
curl "http://localhost:8080/api/expenses/top-categories?limit=3"
```

### 3. Test Prefix Sum

```bash
# Test cumulative expenses
curl "http://localhost:8080/api/expenses/cumulative?startMonth=0&endMonth=5"
```

### 4. Test Graph Settlement

```bash
# Test family settlement
curl "http://localhost:8080/api/family-groups/1/settlement?startDate=2024-01-01&endDate=2024-12-31"
```

## 🔍 Performance Analysis

### Time Complexities

| Operation | Trie | Max Heap | Graph | Prefix Sum | HashMap |
|-----------|------|----------|-------|------------|---------|
| Search | O(k) | O(1) | O(n²) | O(1) | O(1) |
| Insert | O(k) | O(log n) | O(1) | O(n) | O(1) |
| Delete | O(k) | O(log n) | O(n²) | O(n) | O(1) |
| Top K | O(k log n) | O(k log n) | N/A | N/A | O(n log n) |

Where:
- k = length of search term
- n = number of elements

### Space Complexities

| Data Structure | Space Complexity |
|----------------|------------------|
| Trie | O(ALPHABET_SIZE × k × n) |
| Max Heap | O(n) |
| Graph | O(n²) |
| Prefix Sum | O(n) |
| HashMap | O(n) |

## 🚨 Troubleshooting

### Common Issues

#### 1. Database Connection Error

**Error**: `Communications link failure`

**Solution**: 
- Verify MySQL is running
- Check database credentials in `application.properties`
- Ensure database `expense_tracker` exists

#### 2. Port Already in Use

**Error**: `Port 8080 is already in use`

**Solution**:
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <PID> /F

# Kill process (Linux/Mac)
kill -9 <PID>
```

#### 3. Frontend Build Errors

**Error**: `Module not found`

**Solution**:
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

#### 4. CORS Issues

**Error**: `CORS policy violation`

**Solution**: Verify backend CORS configuration in `application.properties`:
```properties
spring.web.cors.allowed-origins=http://localhost:3000
```

### Performance Issues

#### 1. Slow Search

- Verify Trie is properly initialized with common terms
- Check if search suggestions are cached
- Monitor database query performance

#### 2. Memory Issues

- Monitor heap usage during large dataset operations
- Consider implementing pagination for large result sets
- Use database indexes for frequently queried fields

## 📈 Monitoring and Logging

### Enable Debug Logging

Add to `application.properties`:
```properties
logging.level.com.expensetracker=DEBUG
logging.level.org.springframework.security=DEBUG
```

### Monitor DSA Performance

The application logs performance metrics for DSA operations:
- Trie search response times
- Heap operation counts
- Graph settlement calculation times
- Prefix sum query performance

## 🔒 Security Considerations

### JWT Configuration

Update JWT secret in `application.properties`:
```properties
jwt.secret=your-very-long-and-secure-secret-key-here
```

### Database Security

- Use strong passwords
- Limit database user permissions
- Enable SSL connections in production
- Regular security updates

## 🚀 Production Deployment

### Environment Variables

Set these environment variables in production:
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password
export JWT_SECRET=production-secret-key
```

### Docker Deployment

```bash
# Build backend
cd backend
mvn clean package -DskipTests
docker build -t expense-tracker-backend .

# Build frontend
cd frontend
npm run build
docker build -t expense-tracker-frontend .

# Run containers
docker run -p 8080:8080 expense-tracker-backend
docker run -p 80:80 expense-tracker-frontend
```

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://reactjs.org/docs/)
- [Tailwind CSS Documentation](https://tailwindcss.com/docs)
- [MySQL Documentation](https://dev.mysql.com/doc/)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Implement your changes
4. Add tests for new DSA implementations
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

---

**Happy Coding! 🎉**

For any issues or questions, please check the troubleshooting section or create an issue in the repository.
