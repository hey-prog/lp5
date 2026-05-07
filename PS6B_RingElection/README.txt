PS6B_RingElection
=================

Aim/Object
----------
Implement Ring-Based Election Algorithm and display election and coordinator messages exchanged between processes.

Theory (short)
--------------
- Processes are arranged in a logical ring.
- An initiator sends an ELECTION message around the ring containing IDs.
- When the message returns to initiator, it selects the highest ID as coordinator.
- COORDINATOR message is then circulated to inform everyone.

File Structure
--------------
PS6B_RingElection/
  src/
    RingProcess.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS6B_RingElection username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS6B_RingElection
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
We will run 3 processes in a ring:
P1 -> P2 -> P3 -> P1

Ports:
P1: 9101
P2: 9102
P3: 9103

Machine start order:
1) Start all processes (any order)
2) Start election from exactly one process (startElection=true)

Example across two machines:
- Student PC: P1 and P2
- Client PC:  P3

1) Student PC (P1):
   java -cp out RingProcess 1 9101 <STUDENT_PC_IP> 9102 true

2) Student PC (P2):
   java -cp out RingProcess 2 9102 <CLIENT_PC_IP> 9103 false

3) Client PC (P3):
   java -cp out RingProcess 3 9103 <STUDENT_PC_IP> 9101 false

Sample Output (short)
---------------------
P1:
  P1 -> ELECTION started
  P1 <- COORDINATOR is P3

P2:
  P2 <- ELECTION (init=P1) list=1,2
  P2 <- COORDINATOR is P3

P3:
  P3 <- ELECTION (init=P1) list=1,2,3
  P1 computed COORDINATOR = P3

Common Errors and Fixes
-----------------------
1) Connection refused
   - Next process not started OR wrong IP/port.

2) Infinite loop of COORDINATOR
   - Ensure ring is correct (P3 next is P1, etc.).

Viva Questions
--------------
1) Why ring election is fair?
2) Which message travels around the ring?
3) Compare time complexity of Ring vs Bully.

2-Machine Setup Explanation (short)
-----------------------------------
- Each process forwards ELECTION and COORDINATOR messages to next process.
- Highest ID becomes coordinator.

