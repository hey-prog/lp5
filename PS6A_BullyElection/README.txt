PS6A_BullyElection
==================

Aim/Object
----------
Implement Bully Algorithm for leader election and display all messages exchanged between processes.

Theory (short)
--------------
- Each process has a unique numeric ID.
- When a process detects coordinator failure, it sends ELECTION to all higher-ID processes.
- If no higher process responds (OK), it becomes coordinator and broadcasts COORDINATOR.
- If a higher process responds, the caller waits for coordinator announcement.

File Structure
--------------
PS6A_BullyElection/
  src/
    BullyProcess.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS6A_BullyElection username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS6A_BullyElection
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
We will run 3 processes: P1, P2, P3 (highest ID should become coordinator).

Ports:
P1: 9001
P2: 9002
P3: 9003

Machine start order:
1) Start P3, P2, P1 (any order is OK, but start all before election)
2) Trigger election from P1 (startElection=true)

Example across two machines:
- Student PC: run P1 and P2
- Client PC:  run P3

1) Client PC (run P3):
   java -cp out BullyProcess 3 9003 "1@<STUDENT_PC_IP>:9001,2@<STUDENT_PC_IP>:9002" false

2) Student PC (run P2):
   java -cp out BullyProcess 2 9002 "1@<STUDENT_PC_IP>:9001,3@<CLIENT_PC_IP>:9003" false

3) Student PC (run P1 and start election):
   java -cp out BullyProcess 1 9001 "2@<STUDENT_PC_IP>:9002,3@<CLIENT_PC_IP>:9003" true

Sample Output (short)
---------------------
P1:
  P1 starts election (manual)
  P1 -> ELECTION|1 to P2
  P1 <- OK from P2
  P1 -> ELECTION|1 to P3
  P1 <- OK from P3
  P1 waits for COORDINATOR message...
  P1 <- COORDINATOR is P3

P3:
  P3 <- ELECTION from P1
  P3 becomes COORDINATOR
  P3 -> COORDINATOR to P2
  P3 -> COORDINATOR to P1

Common Errors and Fixes
-----------------------
1) Connection refused
   - One of the processes not started OR wrong IP/port in peerList.

2) No coordinator message seen
   - Ensure highest-ID process is running and reachable.

Viva Questions
--------------
1) Why is it called “Bully” algorithm?
2) What happens when highest-ID process fails?
3) What messages are exchanged in the algorithm?
4) Compare Bully vs Ring election.

2-Machine Setup Explanation (short)
-----------------------------------
- Each process listens on its port.
- When election starts, ELECTION and OK messages are exchanged.
- Highest ID announces itself using COORDINATOR message.

