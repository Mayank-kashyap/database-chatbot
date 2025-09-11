// Sample data script for MongoDB testing
// Run this in MongoDB shell or MongoDB Compass

// Switch to the database
// Replace 'your_database_name' with your actual database name
use your_database_name

// Create sample users collection
db.users.insertMany([
  {
    name: "John Doe",
    email: "john@example.com",
    age: 30,
    city: "New York",
    createdAt: new Date("2025-08-15T10:23:45Z"),
    status: "active"
  },
  {
    name: "Jane Smith",
    email: "jane@example.com",
    age: 25,
    city: "Los Angeles",
    createdAt: new Date("2025-08-16T14:12:10Z"),
    status: "active"
  },
  {
    name: "Bob Johnson",
    email: "bob@example.com",
    age: 35,
    city: "Chicago",
    createdAt: new Date("2025-08-10T09:30:00Z"),
    status: "inactive"
  },
  {
    name: "Alice Brown",
    email: "alice@example.com",
    age: 28,
    city: "Miami",
    createdAt: new Date("2025-08-17T16:45:30Z"),
    status: "active"
  }
])

// Create sample products collection
db.products.insertMany([
  {
    name: "Laptop",
    category: "Electronics",
    price: 999.99,
    stock: 50,
    sales: 150
  },
  {
    name: "Smartphone",
    category: "Electronics",
    price: 699.99,
    stock: 100,
    sales: 300
  },
  {
    name: "Headphones",
    category: "Electronics",
    price: 199.99,
    stock: 75,
    sales: 120
  },
  {
    name: "Coffee Maker",
    category: "Home",
    price: 89.99,
    stock: 30,
    sales: 45
  },
  {
    name: "Running Shoes",
    category: "Sports",
    price: 129.99,
    stock: 60,
    sales: 90
  }
])

// Create sample orders collection
db.orders.insertMany([
  {
    orderId: "ORD001",
    userId: "john@example.com",
    products: ["Laptop", "Headphones"],
    total: 1199.98,
    status: "completed",
    orderDate: new Date("2025-08-15T11:00:00Z")
  },
  {
    orderId: "ORD002",
    userId: "jane@example.com",
    products: ["Smartphone"],
    total: 699.99,
    status: "completed",
    orderDate: new Date("2025-08-16T15:00:00Z")
  },
  {
    orderId: "ORD003",
    userId: "bob@example.com",
    products: ["Coffee Maker", "Running Shoes"],
    total: 219.98,
    status: "pending",
    orderDate: new Date("2025-08-17T10:00:00Z")
  }
])

print("Sample data inserted successfully!")
print("Collections created: users, products, orders")
print("You can now test the Natural Language Query Service with questions like:")
print("- 'Show me all users who registered in the last 7 days'")
print("- 'Find products with price greater than 500'")
print("- 'Show completed orders'")
print("- 'Find the top 3 products by sales'")
