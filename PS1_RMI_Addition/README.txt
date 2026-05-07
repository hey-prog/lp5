PS1_RMI_Addition
================

Aim/Object
----------
Implement a multi-threaded client-server application using Java RMI to perform addition of two numbers on two physical machines.

Theory (short)
--------------
- Java RMI lets a Java program call methods on an object running in another JVM/machine.
- Server creates and binds a remote object in an RMI registry.
- Client looks up the remote object and calls methods as if local.
- RMI server is inherently multi-threaded: each remote call is served on a separate thread.

File Structure
--------------
PS1_RMI_Addition/
  src/
    AddService.java
    AddServiceImpl.java
    Server.java
    Client.java

Prerequisites (Both machines)
-----------------------------
- Ubuntu/Linux
- JDK installed (OpenJDK 8/11/17 is OK)
  Check: java -version
         javac -version

SSH and SCP (every practical)
-----------------------------
From Student PC to connect Client PC:
  ssh username@CLIENT_IP

Copy this folder from Student PC to Client PC:
  scp -r PS1_RMI_Addition username@CLIENT_IP:/destination/path

IP address notes
----------------
- Replace SERVER_IP with the Student PC IP.
- Example: SERVER_IP = 192.168.1.10

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS1_RMI_Addition
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
Machine start order:
1) Student PC (Server machine) first
2) Client PC (Client machine) second

1) Student PC:
   cd PS1_RMI_Addition
   java -cp out Server

2) Client PC:
   cd PS1_RMI_Addition
   java -cp out Client <SERVER_IP> 10 20

Sample Output
-------------
Student PC (server):
  RMI Server started.
  Service name: AddService
  Registry port: 1099
  Keep this terminal running.
  Request: add(10,20) from RMI TCP Connection(1)-...

Client PC (client):
  Result from server = 30

Common Errors and Fixes
-----------------------
1) java.rmi.ConnectException: Connection refused
   - Server not running OR firewall blocks port 1099.
   - Start server first and allow 1099.

2) java.rmi.NotBoundException: AddService
   - Server did not bind correct name.
   - Ensure server shows "Service name: AddService".

3) ClassNotFound / version mismatch
   - Use same compiled classes on both machines (copy folder + recompile).

Viva Questions (practice)
-------------------------
1) What is RMI registry?
2) Why does the remote interface extend Remote?
3) What is a stub?
4) How does RMI achieve multi-threading?
5) Default port of RMI registry?

2-Machine Setup Explanation (short)
-----------------------------------
- Student PC runs `Server` which starts the registry and binds `AddService`.
- Client PC runs `Client`, looks up `AddService` using Student PC IP, and calls `add(a,b)`.

