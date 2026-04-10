# Real-Time Disaster Prediction and Response System

A smart and scalable application that predicts potential disasters in real-time using machine learning and provides actionable response strategies to enhance safety and preparedness.

This system integrates JavaFX (UI) with Spring Boot (backend) and Hibernate (ORM) to deliver a complete end-to-end solution for disaster monitoring and decision-making.



## 🔍 Key Features
- 🌐 Real-time disaster prediction using environmental parameters  
- 🤖 Machine Learning integration using Weka (Naive Bayes)  
- 📊 Prediction with confidence level and severity classification  
- 🚨 Alert system with recommended safety measures  
- 🖥️ JavaFX-based interactive user interface  
- ⚙️ REST API communication between frontend and backend  
- 🗄️ Hibernate ORM for efficient data handling  

---

## 🏗️ Tech Stack
- **Frontend:** JavaFX  
- **Backend:** Spring Boot  
- **ORM:** Hibernate  
- **Machine Learning:** Weka (Naive Bayes)  
- **Language:** Java  

---

## 📌 How It Works
1. User inputs environmental data (temperature, humidity, rainfall, etc.)  
2. Data is sent to backend via REST APIs  
3. ML model processes input and predicts disaster type  
4. System returns prediction with confidence & severity  
5. UI displays alerts and safety solutions  

---

## ▶️ Run the Project
```bash
mvn clean package -DskipTests
mvn javafx:run