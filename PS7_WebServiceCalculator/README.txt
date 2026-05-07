PS7_WebServiceCalculator
========================

Aim/Object
----------
Create and consume a Simple Calculator Web Service supporting add, subtract, multiply, and divide operations.

Theory (short)
--------------
- A web service exposes operations over HTTP.
- Client sends HTTP request with parameters; server computes and returns response.
- Here we use Java built-in HTTP server (no external libraries).

File Structure
--------------
PS7_WebServiceCalculator/
  src/
    CalculatorServer.java
    CalculatorClient.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS7_WebServiceCalculator username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS7_WebServiceCalculator
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
Machine start order:
1) Student PC (Server) first
2) Client PC (Client) second

1) Student PC:
   cd PS7_WebServiceCalculator
   java -cp out CalculatorServer 8080

2) Client PC:
   cd PS7_WebServiceCalculator
   java -cp out CalculatorClient <SERVER_IP> 8080 add 10 20
   java -cp out CalculatorClient <SERVER_IP> 8080 sub 10 3
   java -cp out CalculatorClient <SERVER_IP> 8080 mul 7 6
   java -cp out CalculatorClient <SERVER_IP> 8080 div 10 2

Sample Output
-------------
Client PC:
  Request: http://192.168.1.10:8080/add?a=10&b=20
  RESULT=30.0

Common Errors and Fixes
-----------------------
1) Connection refused
   - Server not running OR firewall blocks port 8080.

2) ERROR=Division by zero
   - Provide b != 0 for div.

Viva Questions
--------------
1) What is an HTTP endpoint?
2) Difference between REST and SOAP?
3) What is a query parameter?
4) Why web service is platform independent?

2-Machine Setup Explanation (short)
-----------------------------------
- Student PC runs `CalculatorServer` exposing /add, /sub, /mul, /div endpoints.
- Client PC runs `CalculatorClient` which calls these endpoints and prints result.

