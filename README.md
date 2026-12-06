# MCLDP Lab 01 — Multi-Channel Banking System

**University:** Abdelhamid Mehri University — Constantine 2 (Faculty of NTIC, TLSI Department)  
**Module:** Software Design Methods and Design Patterns (MCLDP)  
**Students:** Leksir Seif Elislam & Yahiouche Karam Ellah (Group 2)  

## Overview
A Java 17 (Swing GUI) Multi-Channel Banking System structured strictly under **MVC**, simulating three concurrent channels (**ATM Terminal**, **Mobile Banking App**, and **Admin Back-Office Desk**) sharing a single ledger.

## Design Patterns Implemented
- **Singleton (Creational):** `model/CentralBankLedger.java` — Thread-safe shared ledger across all 3 channels.
- **Adapter (Structural):** `model/adapter/InterbankTransferAdapter.java` — Adapts `LegacyIso8583Network` to `InterbankGateway`.
- **Command (Behavioral):** `model/command/TransactionInvoker.java` & `*Command.java` — Encapsulates transactions with audit history and LIFO undo rollback.
- **Observer (Behavioral):** `model/observer/LedgerSubject.java`, `LedgerObserver.java`, `AuditFileLoggerObserver.java` & Controllers — Broadcasts ledger updates to all 3 channel views and `bank_audit.log`.

## Report
The full lab report (justifications, code reference map, and UML diagrams) is included in [`MCLDP_Lab01_Report.pdf`](./MCLDP_Lab01_Report.pdf).

## Run
Requires JDK 17+. Double-click `run.bat` or run:
```bat
run.bat
```
