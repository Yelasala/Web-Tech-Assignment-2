# Student Health and Medical Services Portal

A simple web application for booking and managing student medical appointments, built with Java 17, NetBeans 25, GlassFish 7.0.1, and Java DB (Derby).

## 1. Download and Open the Project
1. Download the project folder as a **ZIP** file from GitHub and unzip it.
2. Move the unzipped project folder into your **NetBeansProjects** folder.
3. Open **Apache NetBeans 25**, click **File > Open Project**, and select the project folder.
4. Right-click the project, select **Properties > Libraries**, and make sure **Java Platform** is set to **JDK 17** (or **Zulu 17**).
5. Under **Properties > Run**, confirm the server is set to **GlassFish Server 7.0.1**.

## 2. Set Up the Database
1. In NetBeans, open the **Services** tab on the left.
2. Expand **Databases**, right-click **Java DB**, and click **Start Server**.
3. Right-click **Java DB** again and click **Create Database**.
4. Enter **`health_portal_db`** as the **Database Name**, leave **User Name** and **Password** completely empty, and click **OK**.
5. Right-click the new `jdbc:derby://localhost:1527/health_portal_db` connection and click **Connect**.
6. Open **`schema.sql`** from the project folder, copy its contents into the Derby SQL command window (**Execute Command...**), and click **Run SQL** to create the tables.
7. Open **`data.sql`** from the project folder, copy its contents into the same SQL command window, and click **Run SQL** to insert the test users and sample appointment.

## 3. Run the Application
1. In the **Projects** tab, expand **Web Pages**, right-click **`login.jsp`**, and click **Run File**.
2. Once the browser opens at `http://localhost:8080/HealthPortal/login.jsp`, sign in using one of the test accounts below:
   * **Student Account:** Username `student1` | Password `pass123`
   * **Doctor Account:** Username `doctor1` | Password `pass123`
