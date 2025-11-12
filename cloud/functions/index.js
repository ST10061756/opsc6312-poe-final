const functions = require('firebase-functions');
const admin = require('firebase-admin');
const express = require('express');
const cors = require('cors');

admin.initializeApp();
const db = admin.firestore();

const app = express();
app.use(cors({ origin: true }));

const fallbackInsights = [
  {
    id: 'cape-town-food-safari',
    title: 'Cape Town Night Food Safari',
    city: 'Cape Town',
    province: 'Western Cape',
    summary: 'Join a chef-led tasting through Woodstock with street food, craft beer, and live music.',
    startDate: 'Every Thu & Sat',
    price: 'From R650',
    bookingUrl: 'https://www.getyourguide.com/cape-town-l103/night-food-safari',
    tags: ['Foodie', 'Nightlife'],
    imageUrl: 'https://images.unsplash.com/photo-1527169402691-feff5539e52c?auto=format&fit=crop&w=800&q=80'
  },
  {
    id: 'drakensberg-sunrise',
    title: 'Drakensberg Amphitheatre Sunrise Hike',
    city: 'Royal Natal',
    province: 'KwaZulu-Natal',
    summary: 'Guided 6km hike culminating in a sunrise coffee ceremony overlooking the Amphitheatre.',
    startDate: 'Daily departures',
    price: 'R480 pp',
    bookingUrl: 'https://www.viator.com/en-ZA/KwaZulu-Natal-tours/Hiking-and-Camping',
    tags: ['Adventure'],
    imageUrl: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=800&q=80'
  }
];

app.get('/insights', async (req, res) => {
  try {
    const snapshot = await db
      .collection('insights')
      .orderBy('updatedAt', 'desc')
      .limit(parseInt(req.query.limit || '10', 10))
      .get();

    if (snapshot.empty) {
      return res.status(200).json({ insights: fallbackInsights });
    }

    const insights = snapshot.docs.map((doc) => ({ id: doc.id, ...doc.data() }));
    res.status(200).json({ insights });
  } catch (error) {
    console.error('Error loading insights', error);
    res.status(200).json({ insights: fallbackInsights, error: error.message });
  }
});

exports.exploreoInsights = functions.region('us-central1').https.onRequest(app);


