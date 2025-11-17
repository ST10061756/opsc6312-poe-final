YOUTUBE LINK:
https://youtu.be/tgjudpLY2Fk?feature=shared  
 
Table of Contents
Purpose	2
Release Notes	2
Core Features	2
Design Considerations	3
Tech Stack	4
Geoapify API Integration	4
Exploreo Application	5
Utilization of GitHub and GitHub Actions	10
Contributors	11
License	12
Conclusion	12
AI Write-Up: AI Usage in the Exploreo App Development	12
Reference List	15


 
Exploreo – Tourism Application by Cosmic Developers
Purpose
Exploreo is an innovative tourism application developed by Cosmic Developers to showcase South Africa’s diverse travel destinations across all nine provinces.
It enhances the travel experience by combining personalization, accessibility, and smart location features, allowing users to plan, explore, and manage their trips easily — both online and offline.
The app encourages cultural discovery while supporting local tourism through features like Bookmarks, Itinerary Planning, and Province-Based Recommendations.
Release Notes 
Feature	What’s New
 Bookmarks	Never lose track of your favourite spots! Users can save, view, and remove bookmarked destinations, and access them offline anytime, anywhere.
 Itinerary Planning	Plan your perfect trip with ease! Add attractions from maps or bookmarks and customize your day-to-day schedule to make the most of every adventure.
 Explore the Nine Provinces	Discover the best of South Africa! Get curated lists of must-see attractions in each province and uncover new experiences while embracing the country’s rich culture and diversity.
Core Features
Feature	Description
Offline Mode	Access guides, maps, and saved itineraries without internet.
Multi-Language Support	Operates in English and one Indigenous South African language.
Guided Tours	Pre-designed adventure and cultural tours for tourists.
Interactive Maps	Location-based search with filters for nature, food, and culture.
Reviews & Ratings	Users can rate, review, and share their travel experiences.
Notifications	Sends itinerary updates, travel reminders, and alerts.
Design Considerations
User Experience (UX)
•	Simple, intuitive navigation suitable for all age groups.
•	Personalized itinerary and bookmark management.
•	Offline-first functionality for reliable usability in remote areas.
User Interface (UI)
•	Inspired by South African cultural aesthetics.
•	Modern design with adaptive layouts for mobile devices.
•	Clear visual hierarchy and accessible colour contrast.
Security
•	User authentication via Firebase Auth.
•	Encrypted data storage and secure cloud synchronization.
•	All network requests use HTTPS for safe communication.
Performance & Scalability
•	Optimized API calls and caching for fast performance.
•	Firebase backend ensures scalability for a growing user base.
•	Smooth map rendering through efficient Geoapify API integration.
Tech Stack
Component	Technology
Frontend	Kotlin (Android)
Backend	Google Cloud Platform
Database & Authentication	Firebase Firestore & Firebase Auth
Maps & Geolocation	Geoapify API
Cloud Storage	Google Cloud Storage
Notifications	Firebase Cloud Messaging (FCM)
Geoapify API Integration
Exploreo integrates the Geoapify API to enhance its location-aware and mapping capabilities.
Key API Features Used:
•	Geocoding & Reverse Geocoding — Converts coordinates and addresses.
•	Autocomplete Search — Suggests relevant destinations as the user types.
•	Province-Based Filtering — Displays places of interest within selected provinces.
This integration supports Exploreo’s innovative “Places to Visit in the Nine Provinces” feature, giving users region-specific insights and travel ideas.
Exploreo Application 
🧭 Explore Our App
Get a quick look at our app in action! Below, we have included screenshots displaying the clean interface, key features, and overall user experience. These images highlight how the app looks and feels — from navigation to core functionality.
Note: The app runs directly on Android devices, so there is no need for an emulator. Once the necessary license is purchased, it will be ready for publication on the Google Play Store.

🔐 Login & Sign Up
Below are screenshots of the Login and Sign-Up pages.
Here, users can securely log into the app using their credentials.
If they are new, they can easily create an account to get started and access all the app’s features.







🏠 Home Page
The screenshots below showcase the Home Page of the app.
This section features the Local Highlight of the Week, where users can view detailed information about the highlighted destination and bookmark it for their next adventure.
Additionally, users can explore the different provinces, each offering a variety of activities and experiences to discover. From here, they can easily navigate, bookmark, and plan their next trip all in one place.















📌 Bookmarks & Planner
The following screenshots highlight the Bookmarks and Planner tabs of the app.
In the Bookmarks tab, users can easily view all the destinations they have saved while exploring the app — perfect for keeping track of future adventures.
The Planner tab helps users organize their trips efficiently. Here, they can set a trip budget, log expenses, and use a packing checklist to ensure they do not forget anything. It also includes a trip planner feature that allows users to outline and manage their travel plans for a smoother, more enjoyable experience.
 








📝 Journal
The next screenshots display the Journal tab, where users can document their travels.
For each journal entry, users can give it a title, add detailed notes, record how the trip made them feel, and include other personal reflections. This feature allows users to capture memories and reflect on their travel experiences all in one place.
 








⚙️ Settings
The screenshot below highlights the Settings tab, where users can customize their app experience.
Here, they can:
•	Choose their preferred language.
•	Adjust map settings.
•	Select the image quality for a better viewing experience.
•	View and manage their account details.
•	Log out of the app securely.
This tab gives users full control over their app preferences and personal information.
📍 Notifications, Location & Map
The last screenshots display how the app interacts with the user and displays locations:
1.	Notifications Prompt – The app asks users whether they would like to allow or deny notifications, keeping them informed about updates and highlights.
2.	Location Permission – Users can choose whether to allow the app to access their device’s location, enabling personalized navigation and local suggestions.
3.	Map Overview – On the Map tab, the map displays activity locations with red markers, shows where the user has been, and provides a detailed view of South Africa, helping users plan and explore their trips efficiently.


Utilization of GitHub and GitHub Actions
GitHub Usage
GitHub served as the main platform for project management and collaboration.
•	Created a dedicated repository for the Exploreo project.
•	Added a README.md file to document all project details, including purpose, features, setup, and technical specifications.
•	Used branches and pull requests to manage new feature additions (e.g., bookmarks, itinerary planning).
•	Issues and commits were used to track development progress and bug fixes.
GitHub Actions Usage
GitHub Actions were used to automate key tasks related to the project and documentation:
Automated Task	Purpose
Documentation Generation	Automatically updates and validates the README.md structure when changes are pushed.
Running Tests	Executes automated tests to ensure that recent commits do not break existing features.
Updating Badges	Refreshes status badges (build, test, license) in the README for real-time project health indicators.

Contributors
Name	Role	Contribution
Puleng Mokale	Developer	Core app development, Geoapify integration, and Bookmarks feature
Unako Tshiki	UI/UX Designer	Interface layout, itinerary planner, and province-based views
Palesa Mthimunye	Tester & Documentation Lead	Testing, debugging, and project documentation (README & setup)
License
This project is licensed under the MIT License — allowing use, modification, and distribution under open-source terms.
Conclusion
Exploreo transforms the tourism experience in South Africa by merging personalized travel planning, interactive exploration, and smart location awareness.
The app’s Bookmarks, Itinerary Planning, and Nine Province Explorer features provide a tailored experience for both local and international travellers.
By using GitHub for collaboration and GitHub Actions for automation — including documentation generation, test automation, and status badge updates — the Cosmic Developers team maintained a structured, efficient, and professional development workflow.
AI Write-Up: AI Usage in the Exploreo App Development
We did make use of artificial intelligence (AI) tools during the creation of the Exploreo tourism application, which helped us to organize the work process, decision-making, and improve the functionality of the app. We mostly used ChatGPT because it helped us with brainstorming, debugging, API integration and organization of professional documentation. We have applied AI to different development steps, which have guaranteed efficiency, accuracy, and innovation in the project.

Firstly, we used AI to discover new features to add to Exploreo app. With the help of ChatGPT, we have analysed the currently existing tourism apps and discussed the possible ways of improving them to make them user-friendly and competitive. We found important characteristics of the AI, including customized itinerary creating, bookmarking, and province-specific suggestions among the nine provinces of South Africa via our repeated conversations with the AI. ChatGPT was used to streamline these concepts, proposing feasible methods to implement them with considering user experience, offline support, data management. This enabled us to concentrate our actions around features that will enhance travel planning of our users (OpenAI, 2025).

Secondly, AI helped us with connectivity of Exploreo to the REST API. ChatGPT demonstrated that the mobile client contacts the server via HTTP requests (GET, POST, PUT, DELETE), and their data is exchanged in the format of the JSON. It also helped us to make safe and effective API calls, retrieve attraction information, store user itineraries, and responding to the app, as well as AI recommended allocating error management and synchronization logic to access offline, which is a fundamental aspect of Exploreo (OpenAI, 2025).

In addition to design and integration, ChatGPT was useful in debugging and correcting faults in code. In the case of runtime error, compilation error, or other problems related to API connectivity, we used ChatGPT to understand the problem and get step-by-step definitions. The AI recommended the corrections to be made in the code, the best practices of integration between Kotlin and Firebase, and the measures that could be taken to guarantee that the communication between the app and the back end will be smooth. This saved us a great deal of time in development and assisted us to keep a tidy and serviceable codebase (OpenAI, 2025).

We have also used GitHub Copilot, the AI-based assistant integrated into GitHub. Copilot provided suggestions in code in real-time and assisted in automating pointless coding routines, including the creation of bookmark control logic, itinerary planner logic, and map-based interactive capabilities. As a team, ChatGPT and Copilot enabled us to concentrate on a higher level of planning and design, and, at the same time, they provided accuracy when it comes to implementing codes (OpenAI, 2025).

Lastly, AI also helped us to write a professional README file. ChatGPT also gave information on structure, formatting, and clarity of content. Based on AI-generated templates and examples, we have produced a README that pronounces the intention of Exploreo, novel functionality, installation steps, technological stack, and contributors in a straightforward manner, which can be used both in academia and in general within GitHub (OpenAI, 2025).

In conclusion, AI applications such as ChatGPT and GitHub Copilot played a significant role in the ideation of features, debugging of code, connecting with REST APIs, and developing documentation. They assisted our group to create an excellent quality, functional, and innovative tourism application in an effective way.

 
Reference List
OpenAI, 2025. ChatGPT conversation with GPT-5 on connecting to a REST API using Kotlin. [Online]. Available at: https://chat.openai.com/ [Accessed 27 October 2025].
OpenAI, 2025. ChatGPT conversation: How to format a README file. [Online]. Available at: https://chat.openai.com/ [Accessed 10 November 2025].
OpenAI, 2025. Chat with GPT-5 about innovative features for a tourism application. [Online] Available at: https://chat.openai.com/ [Accessed 20 August 2025].
Sheremetyeva, E. 2021. How to use Microsoft Word to write a README.md file for your GitHub project, Medium, 2 February 2025. [Blog]. Available at: https://sheremetyeva.medium.com/how-to-use-microsoft-word-to-write-a-reame-md-file-for-your-github-project-f47de2965f1f [Accessed 12 November 2025]. 

