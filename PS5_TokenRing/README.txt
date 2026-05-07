PS5_TokenRing
=============

Aim/Object
----------
Implement Token Ring Mutual Exclusion algorithm where a process enters the critical section only when it holds the token.

Theory (short)
--------------
- A unique token circulates in a logical ring of processes.
- Only the token holder can enter the critical section (CS).
- After leaving CS, process forwards the token to the next process.

File Structure
--------------
PS5_TokenRing/
  src/
    TokenProcess.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS5_TokenRing username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS5_TokenRing
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
We will run 3 processes in a ring:
P1 -> P2 -> P3 -> P1

Choose ports:
P1: 8001
P2: 8002
P3: 8003

Machine start order:
1) Start ALL processes (P1, P2, P3)
2) Only one process should startToken=true (generates initial token)

Example distribution across two machines:
- Student PC: run P1 and P2
- Client PC:  run P3

1) Student PC (terminal-1) start P1 (start token here):
   java -cp out TokenProcess 1 8001 <STUDENT_PC_IP> 8002 true

2) Student PC (terminal-2) start P2:
   java -cp out TokenProcess 2 8002 <CLIENT_PC_IP> 8003 false

3) Client PC (terminal-1) start P3:
   java -cp out TokenProcess 3 8003 <STUDENT_PC_IP> 8001 false

Notes
-----
- Replace <STUDENT_PC_IP> with Student PC IP.
- Replace <CLIENT_PC_IP> with Client PC IP.

Sample Output
-------------
P1:
  P1 generated initial TOKEN
  P1 ENTER CS
  P1 EXIT  CS

P2:
  P2 ENTER CS
  P2 EXIT  CS

P3:
  P3 ENTER CS
  P3 EXIT  CS

Common Errors and Fixes
-----------------------
1) Connection refused while forwarding token
   - Next process not started OR wrong IP/port.

2) Multiple tokens
   - More than one process started with startToken=true. Use only one.

Viva Questions
--------------
1) Why token prevents race conditions?
2) What happens if token is lost?
3) Compare token ring and centralized mutual exclusion.

2-Machine Setup Explanation (short)
-----------------------------------
- Each process listens on a port and forwards token to the next machine/port.
- Only token holder prints ENTER/EXIT CS.

