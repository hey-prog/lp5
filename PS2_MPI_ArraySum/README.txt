PS2_MPI_ArraySum
================

Aim/Object
----------
Implement distributed array sum using MPI where the root process distributes array elements to worker processes and computes the total sum.

Theory (short)
--------------
- MPI has a root (rank 0) that can scatter data to workers and then gather results.
- Here we implement the same idea using Java sockets (Java-only practical).
  Root = server, Workers = clients.

File Structure
--------------
PS2_MPI_ArraySum/
  src/
    Root.java
    Worker.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS2_MPI_ArraySum username@CLIENT_IP:/destination/path

IP address notes
----------------
- Replace ROOT_IP / SERVER_IP with the Student PC IP.

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS2_MPI_ArraySum
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
Machine start order:
1) Student PC (Root) first
2) Client PC (Workers) next

1) Student PC (Root):
   cd PS2_MPI_ArraySum
   java -cp out Root 5000 3

2) Client PC (start 3 workers in 3 terminals):
   cd PS2_MPI_ArraySum
   java -cp out Worker <ROOT_IP> 5000
   java -cp out Worker <ROOT_IP> 5000
   java -cp out Worker <ROOT_IP> 5000

Sample Output
-------------
Student PC:
  Root started on port 5000, waiting for 3 workers...
  Worker connected: /192.168.1.20:xxxxx
  Sent 4 elements to worker#1
  Sent 4 elements to worker#2
  Sent 4 elements to worker#3
  Received partial sum from worker#1 = 17
  Received partial sum from worker#2 = 22
  Received partial sum from worker#3 = 39
  FINAL SUM = 78

Client PC (each worker):
  Worker computed partial sum = 17

Common Errors and Fixes
-----------------------
1) Connection refused
   - Root not started OR wrong IP/port.

2) Stuck waiting
   - Root started with numWorkers=3 but you started fewer workers.

Viva Questions
--------------
1) What is scatter/gather in MPI?
2) What is the role of root process?
3) What is a partial sum?

2-Machine Setup Explanation (short)
-----------------------------------
- Student PC runs `Root` and waits for N workers.
- Client PC runs N `Worker` processes which connect, receive chunk, compute sum, send back.

