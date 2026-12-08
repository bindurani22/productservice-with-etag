# ProductService-with-ETag Demonstration
A simple Spring Boot REST API that demonstrates the use of  **ETags (Entity Tags)** for efficient resource caching and optimistic concurrency control.

This project demonstrates how ETags can be used to:

- Avoid unnecessary data transfers using conditional GET requests.
- Prevent simultaneous updates and mid-air collisions using conditional PUT requests.

For a further explanation of ETags and their benefits, refer to the article 
[Understanding ETags and Their Benefits](https://medium.com/@bindurani_22/understanding-etags-and-their-benefits-dd5014790999).

---

## APIS

| HTTP Method | End point          | Description                                                                       |
|-------------|--------------------|-----------------------------------------------------------------------------------|
| GET         | /api/products      | Retrieve list of all products                                                     |
| GET         | /api/products/{id} | Retrieve a product and validate its ETAg using If-None-Match list of all products |
| POST        | /api/products      | Create a product and return its ETag                                              |
| PUT         | /api/products/{id} | Update a product using If-Match to avoid concurrent updates                       |

---
## Running the Application 

### Prerequisites: Java 21

### Clone the repository: 

    git clone https://github.com/bindurani22/productservice-with-etag.git
    cd productservice-with-etag

### Run using Maven wrapper
    ./mvnw spring-boot:run

### For windows
    mvnw.cmd spring-boot:run

---
## Technology Stack

| Technology  | Version       |
|-------------|---------------|
| Java        | 21            |
| Spring Boot | 4.1.3         |
| Maven       | Maven wrapper |