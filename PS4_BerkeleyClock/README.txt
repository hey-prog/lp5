PS4_BerkeleyClock
=================

Aim/Object
----------
Implement Berkeley Clock Synchronization Algorithm between two machines.

Theory (short)
--------------
- Berkeley algorithm synchronizes clocks by asking each machine its current time,
  computing offsets, and sending corrections (no external time source needed).
- With 2 machines:
  Master (Student PC) asks Slave (Client PC) for its time and sends correction.

File Structure
--------------
PS4_BerkeleyClock/
  src/
    Master.java
    Slave.java

SSH and SCP (every practical)
-----------------------------
ssh username@CLIENT_IP
scp -r PS4_BerkeleyClock username@CLIENT_IP:/destination/path

Compilation Commands (run on BOTH machines)
-------------------------------------------
cd PS4_BerkeleyClock
mkdir -p out
javac -d out src/*.java

Execution Commands (2-machine setup)
------------------------------------
Machine start order:
1) Client PC (Slave) first
2) Student PC (Master) second

1) Client PC (Slave):
   cd PS4_BerkeleyClock
   java -cp out Slave 7000

2) Student PC (Master):
   cd PS4_BerkeleyClock
   java -cp out Master <CLIENT_IP> 7000

Sample Output
-------------
Student PC:
  Master time (ms): 1715060000000
  Slave  time (ms): 1715060000420
  Difference (slave-master) = 420 ms
  Sending adjustment to slave: -420 ms
  Done.

Client PC:
  Adjusted by -420 ms. New offset=-420 ms

Common Errors and Fixes
-----------------------
1) Connection refused
   - Slave not running or wrong IP/port.

2) Stuck / no output
   - Check firewall allows the port (7000).

Viva Questions
--------------
1) Why Berkeley algorithm is used?
2) Difference between Berkeley and NTP?
3) What is clock drift?
4) What is offset?

2-Machine Setup Explanation (short)
-----------------------------------
- Client PC runs `Slave` which replies TIME and accepts ADJUST.
- Student PC runs `Master` which requests TIME, computes difference, sends ADJUST.

