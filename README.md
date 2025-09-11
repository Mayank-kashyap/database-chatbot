
# Natural Language MongoDB Query Service

A Spring Boot backend service that allows users to ask questions in natural language.
The service uses OpenAI to translate questions into MongoDB queries/aggregations, executes them, and returns:

- Query results
- Database name used
- Collections involved
- The full query/aggregation executed

## 🚀 Features

- 🔗 Connects to MongoDB (configurable in application.properties)
- 🤖 Uses OpenAI GPT API to convert natural language into MongoDB queries/aggregations
- 📊 Executes the queries securely against MongoDB
- 📝 Returns results + database/collection/query details
- ⚡ REST API powered by Spring Boot
- 🌐 **Modern Web UI** for easy interaction
- 📋 **Collection Browser** to view available collections
- 💡 **Example Queries** to help users get started
- 📱 **Responsive Design** that works on desktop and mobile

## 🛠 Tech Stack

- Java 17+
- Spring Boot 3.x
- Spring Data MongoDB
- OpenAI API (via REST client)
- Maven

## 📂 Project Structure

```
src/main/java/com/example/nlquery/
├── controller/      # REST controllers
├── service/         # Business logic + OpenAI integration
├── config/          # Mongo + OpenAI configs
├── model/           # DTOs for requests & responses
└── Application.java # Main Spring Boot app
```

## ⚙️ Configuration

In `src/main/resources/application.properties`:

```properties
# MongoDB Connection
spring.data.mongodb.uri=mongodb+srv://username:password@cluster.mongodb.net/?retryWrites=true&w=majority&appName=app-name

# MongoDB Database Name
spring.data.mongodb.database=your_database_name

# OpenAI API Key (kept for reference, not used by default)
openai.api.key=YOUR_OPENAI_API_KEY

# Local LLM Configuration (Ollama)
local.llm.url=http://localhost:11434/api/generate
local.llm.model=llama2
```

## 📡 API Endpoints

### 1. Ask a Question
**POST** `/api/query`

**Request:**
```json
{
  "question": "Show me all users who registered in the last 7 days"
}
```

**Response:**
```json
{
  "database": "your_database_name",
  "collections": ["users"],
  "query": {
    "createdAt": { "$gte": "2025-08-11T00:00:00Z" }
  },
  "results": [
    { "name": "John Doe", "email": "john@example.com", "createdAt": "2025-08-15T10:23:45Z" },
    { "name": "Jane Smith", "email": "jane@example.com", "createdAt": "2025-08-16T14:12:10Z" }
  ]
}
```

### 2. Health Check
**GET** `/api/health`

### 3. Service Info
**GET** `/api/info`

### 4. Test Controller Endpoints (MongoDB Operations)

#### Create Dummy Order
**POST** `/api/test/orders`

Creates a dummy outward order in the `outward_orders` collection.

**Response:**
```json
{
  "success": true,
  "message": "Dummy order created successfully",
  "orderId": "67725e7822bb2216b0f4f627",
  "orderCode": "#1703123456789",
  "order": { /* full order object */ }
}
```

#### Get Order by ID
**GET** `/api/test/orders/{id}`

Fetches an order by its MongoDB ObjectId.

#### Get Order by Order Code
**GET** `/api/test/orders/code/{orderCode}`

Fetches an order by its order code.

#### Get All Orders
**GET** `/api/test/orders`

Fetches all orders from the `outward_orders` collection.

#### Delete Order by ID
**DELETE** `/api/test/orders/{id}`

Deletes an order by its MongoDB ObjectId.

#### Test Controller Health Check
**GET** `/api/test/health`

## 🧩 Example Flow

1. User asks: *"Find the top 5 products with highest sales last month"*
2. Local LLM converts → Mongo aggregation pipeline
3. Service executes pipeline on sales collection
4. Response includes:
   - Database: your_database_name
   - Collections: sales, products
   - Aggregation pipeline JSON
   - Query results

## ▶️ Running Locally

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- MongoDB Atlas cluster (or local MongoDB)
- Local LLM (Ollama) running on localhost:11434

### Setup

1. **Clone the repository:**
```bash
git clone <repository-url>
cd database-chatbot
```

2. **Configure MongoDB and Local LLM in `application.properties`**

3. **Build the project:**
```bash
mvn clean install
```

4. **Run the application:**
```bash
# Option 1: Using the startup script (recommended)
./start.sh

# Option 2: Using Maven directly
mvn spring-boot:run
```

5. **Access the Web UI:**
Open your browser and navigate to: `http://localhost:8080`

### Using the Web Interface

1. **View Available Collections:** Click the "📋 View Available Collections" button to see all collections in your database
2. **Enter Collection Name:** Type the name of the collection you want to query
3. **Ask Your Question:** Write your question in natural language
4. **Get Results:** Click "🔍 Ask Question" to execute the query and see results

### Example Usage via API:
```bash
curl -X POST http://localhost:8080/api/query \
     -H "Content-Type: application/json" \
     -d '{"question":"Show all customers in Delhi"}'
```

## 🔧 Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
```

The executable JAR will be created in the `target/` directory.

## 📝 Notes

- Make sure to set your OpenAI API key in `application.properties`
- The service uses GPT-3.5-turbo by default
- MongoDB connection is configured for localhost:27017/mydatabase
- The service supports both simple queries and aggregation pipelines

## License

This project is licensed under the MIT License.