# Exploreo Insights Cloud Function

This lightweight Express app runs on Firebase Cloud Functions and serves the curated itineraries that power the **Local Highlights** carousel in the Exploreo app.

## Deploy

```bash
firebase functions:config:set exploreo.project_id="YOUR_PROJECT_ID"
cd cloud/functions
npm install
firebase deploy --only functions:exploreoInsights
```

> Replace `YOUR_PROJECT_ID` with the ID of the Firebase project already linked to the Android app.

## Firestore data model

The function looks for documents in `insights/` with the following shape:

```json
{
  "title": "Sunset Champagne Cruise",
  "city": "Durban",
  "province": "KwaZulu-Natal",
  "summary": "Harbour cruise with a jazz trio every Friday evening.",
  "startDate": "Fridays 17:00",
  "price": "R420 pp",
  "bookingUrl": "https://example.com/sunset-cruise",
  "tags": ["Culture", "Live music"],
  "imageUrl": "https://example.com/cover.jpg",
  "updatedAt": 1731340800000
}
```

If the collection is empty the API falls back to a built-in set of recommendations so the app always has something to display.

## API contract

- **Endpoint:** `GET https://us-central1-YOUR_PROJECT_ID.cloudfunctions.net/exploreoInsights/insights`
- **Query params**
  - `country` – optional, defaults to `za`
  - `limit` – optional, defaults to 10
- **Response:** `{ "insights": [...] }`

Once deployed, update `app/src/main/res/values/strings.xml` and replace `YOUR_PROJECT_ID` in `exploreo_api_base_url` with the actual project ID so the Android client points to the live instance.


