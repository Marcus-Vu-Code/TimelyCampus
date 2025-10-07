SQLite Database was used for the implementation of this assignment.
Dependency was added in pom.xml file.

Note: To view tabular format of all stored Semester Office Hours after saving a new office hours section,
user must close the popups in addition to closing the Define Office Hours page (click red button on top left of window).

POLYMORPHISM:
Polymorphism is implemented in our application through the Searchable interface:
Parent Interface: 
    Searchable
Concrete Child Classes:
    SearchScheduleController
    EditScheduleController

Both classes implement the Searchable interface, which defines the methods initialize() and 
search(String query). This allows them to be used interchangeably where a Searchable type is expected, 
demonstrating interface-based polymorphism.



Anusri: Updated the Search office hours schedule page and the Edit office hours schedule page to include more
information on the table(Student name, schedule date, time slot, course, reason, and comment). Updated both of these 
pages to also have a larger table size and window size. Increased window pop up size of the edit office hours form that 
appears after clicking on an entry that we want to edit. Fixed error with data-prepopulating that wasn't initially working
for the selected entry's course. Organized files into MVC structure.

Emma: Created the fxml for the search office hours schedule page. Helped team members verify mvc and polymorphism.

Marcus: Updated edit button to show edits in table after edits are saved (prior to this the updates would show after the edit office hours is closed and reloaded).
Allowed adjustablity to search table and edit table pages.

Danna: I integrated polymorphism into the project by creating and implementing the Searchable interface. 
I applied this interface to both the Search Office Hours page and the Edit Office Hours page to unify their 
initialize and search functionality. I also connected the Edit Office Hours page to its corresponding edit form 
to enable schedule modification. 

