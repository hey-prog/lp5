PS3_CORBA_StringReverse
======================

Aim/Object
----------
Implement distributed string reversing using CORBA on two physical machines.

Important Note (Java-only)
--------------------------
Classic CORBA ORB packages were removed from modern JDKs. For a simple Java-only practical,
we implement the CORBA idea (remote object + operation call) using a tiny socket protocol:
Client calls operation: REVERSE(text) and gets the result from Server.

Theory (short)
--------------
- CORBA uses IDL-defined interfaces and an ORB to call methods across machines.
- Client sends a request for an operation, server performs it and returns a reply.
- Here: operation name = REVERSE, payload = string.

File Structure
--------------
PS3_CORBA_StringReverse/
  src/
    ReverseServer.java
    ReverseClient.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS3_CORBA_StringReverse username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS3_CORBA_StringReverse
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
Machine start order:
1) Student PC (Server) first
2) Client PC (Client) next

1) Student PC:
   cd PS3_CORBA_StringReverse
   java -cp out ReverseServer 6000

2) Client PC:
   cd PS3_CORBA_StringReverse
   java -cp out ReverseClient <SERVER_IP> 6000 "distributed"

Sample Output
-------------
Client PC:
  Server response: OK|detubirtsid

Student PC:
  Reverse Server started on port 6000
  Handled REVERSE for /192.168.1.20:xxxxx

Common Errors and Fixes
-----------------------
1) Connection refused
   - Server not running or wrong IP/port.

2) Output shows ERROR|Unknown operation
   - Client did not send the correct message format.

Viva Questions
--------------
1) What is ORB in CORBA?
2) What is IDL?
3) Difference between RMI and CORBA?
4) Why do we need a request/reply protocol?

2-Machine Setup Explanation (short)
-----------------------------------
- Student PC runs `ReverseServer` and waits for requests.
- Client PC runs `ReverseClient`, sends "REVERSE|text", and receives reversed string.

