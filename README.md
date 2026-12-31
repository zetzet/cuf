# CUF (Client Utilities & Framework) contains

- utility libraries (this is the "U" part) and an
- application-level framework (the "F" part)

for building GUI applications in Java/Swing or Java/JavaFX.

### It is build to provide
- practical help for details (the libraries part) as well as
- guidance and structure (the framework part)
for developers of rich-client applications.

Using CUF, a developer can build a Java/Swing or Java/JavaFX more easily.    
This is especially true if the application is build in a business environment with a focus on forms based data manipulation ("SCRUD": search, create, read, update, delete) .

### CUF offers:
- **sorting table** (Java Swing)  
  A small but smart JTable extension.
- **callback handling** (Java Swing)  
A handling of Swing Callbacks, that is much easier than the typical addABCListener() interface, and more like the delegate concept of C#/.NET
- **state management** (Java Swing)  
Using the state management it is easy to manage state and act upon state changes.  
A typical use case for the state management is for example "this textfield is visible, if the user has the role manager and it is friday" or "the save button is only activ, if the data was changed and if the date is valid".  
Instead of hand-coding the rules, with the state mangment library, a declarative MVC based approach is taken.  
- **data binding** (Java Swing)  
A binding of model data or data of transport objects to either Swing models or WinForms classes.    
It is based on the ValueModel concept of Smalltalk.
- **server access** (Java Swing/JavaFX)  
A technology-agnostic library to access the core part of the application (perhaps on a server) in a synchronous or asynchronous way.
- **non-visual builder** (Java Swing CUF)
The static part of the UI as well as the callback handling, data binding and state management can be described in a XML file (like XAML/XUL or FXML)
- **structure** (Java Swing/JavaFX)  
Build around a logical definition of what a dialog and an application is, the CUF framework structures an application so that a team of developers can build coherent code