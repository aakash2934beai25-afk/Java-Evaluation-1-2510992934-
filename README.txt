JAVA-P023 - DIGITAL WARRANTY CLAIM TRACKER
Version A: Modular JDBC Console Project + Saved User Details + Pause Menu

NO COLORS / NO GUI / NO LAUNCHER
--------------------------------
All interaction and results appear as plain text in the Eclipse Console.
Main.java is the entry point. Every model, service and repository is a
separate Java file, including the new user profile feature.

HOW TO IMPORT INTO ECLIPSE
--------------------------
1. Extract this ZIP first (do not import the ZIP directly).
2. Open Eclipse IDE for Java Developers, using JDK 17 or newer.
3. File > Import > General > Existing Projects into Workspace > Next.
4. Choose 'Select root directory' and browse to the extracted
   JAVA_P023_Version_A_JDBC_Press_Enter folder that contains .project.
5. Select 'JAVA_P023_Version_A_JDBC_Press_Enter' and click Finish.
6. Expand src > com.warrantytracker and open Main.java.
7. Right-click Main.java > Run As > Java Application.
8. Type a menu number in the Console and press Enter.
9. After each action, press Enter once to return to the main menu.
   Option 0 exits immediately without a pause.

NEW FEATURE: PERSON USING THE APPLICATION
-----------------------------------------
Option 14: Save / update my details
  Enter full name, email, phone number and city.
  The first use saves a new profile. Later uses update the SAME profile.
  Press Enter to keep an existing value during an update.
Option 15: View my saved details
  Shows the saved profile, or a message when none exists.

The user profile is saved in the LOCAL HSQLDB database in the 'data' folder.
After closing and reopening the program, option 15 still shows the details.
Only ONE local profile is stored. No sign-in or online account is involved.

ALL MENU OPTIONS
----------------
 1 Register purchased product    9 View replacement records
 2 View registered products     10 Report: expired warranties
 3 Submit warranty claim       11 Report: pending claims
 4 View all claims             12 Report: product-wise service
 5 Change claim status         13 Add sample records (once)
 6 Add service action          14 Save / update my details
 7 View service actions        15 View my saved details
 8 Add replacement record       0 Exit

QUICK DEMONSTRATION
-------------------
Run Main.java and enter:
  14, your name, your email, your phone, your city
  15 to view your saved details
  13 to add sample product / claim records
   2 to show products
   4 to show claims
  12 to show product-wise service report
   0 to exit
Run Main.java again, enter 15, and verify the profile is still there.

DATABASE / SAVE LOCATION
------------------------
No MySQL setup is needed. The JDBC driver is bundled in lib/hsqldb.jar.
The project creates data/warranty_modular.* automatically at first run.
Do not delete that data folder if you want to keep your records.

UPGRADING FROM THE PREVIOUS MODULAR CONSOLE PROJECT
---------------------------------------------------
The Eclipse project name is different so you can import both side by side.
If you want to keep your EXISTING warranty records, exit both programs,
then copy the old project's ENTIRE data folder into this project folder
before running the new project. The new USER_PROFILES table is then added
automatically without deleting your older product / claim records.
If you prefer an empty project, simply use the ZIP as downloaded.

PRIVACY NOTE
------------
These profile details are stored locally and are not encrypted. Avoid
entering passwords or other sensitive information. Do not share your data
folder if you want the profile to remain private.

JAVA FILES (NEW / CHANGED)
--------------------------
Main.java                    Starts everything; run this file
ConsoleMenu.java             Prints menu, prompts for user details
DatabaseManager.java         Adds user_profiles database table
UserProfile.java             Separate profile model
UserProfileRepository.java   Separate profile JDBC INSERT/UPDATE/SELECT
UserProfileService.java      Separate profile validation / logic

Other separate files are retained for products, claims, services,
replacements, reports and sample data. Java 17+ is required.

TESTS AND OUTPUT
----------------
See output/actual_terminal_output.txt for a real demonstration run.
See output/user_profile_after_restart.txt to confirm saved information.
See output/automated_test_results.txt for tests and tests/RUN_TESTS.txt
for the exact test command. Tests use a temporary working directory.

NEW IN THIS UPDATED VERSION A
-----------------------------
After every menu action, the output remains on screen until you press Enter.
That includes view/list/report screens, adding products or claims, saving user
profiles, and validation errors. Enter 0 to exit immediately.

The pause is implemented in ConsoleMenu.start() and InputUtil.waitForEnter().
All existing repository, business logic, database, and user profile features
remain unchanged. The HSQLDB JDBC driver is included in lib/hsqldb.jar.

If you already imported the older Version A project, this copy has a different
Eclipse project name, so both can coexist. It begins with an empty database.
To carry over your previous saved records, close Eclipse programs before
copying the old project's 'data' folder into this new project directory.
