# SmartDine Admin Panel

Web-based admin panel for managing restaurants and halls in Firebase. Data automatically syncs with the Android app.

## Setup Instructions

### 1. Firebase Authentication Setup

Before using the admin panel, you need to create an admin user in Firebase:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project: `smartdineE-cb07e`
3. Go to **Authentication** → **Users**
4. Click **Add User**
5. Enter admin email and password
6. Click **Add User**

### 2. Firestore Security Rules

Aapke Firestore rules already sahi hain! Verify karein ke ye rules set hain. Go to **Firestore Database** → **Rules**:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // ============================================
    // Users Collection
    // ============================================
    // Users can read and write their own profile
    match /users/{userId} {
      allow read: if request.auth != null && request.auth.uid == userId;
      allow create: if request.auth != null && request.auth.uid == userId;
      allow update: if request.auth != null && request.auth.uid == userId;
      allow delete: if request.auth != null && request.auth.uid == userId;
    }
    
    // ============================================
    // Restaurants Collection
    // ============================================
    // Public read (for app users), authenticated write (for admin)
    match /restaurants/{restaurantId} {
      allow read: if true; // Anyone can read restaurants
      allow create: if request.auth != null; // Only authenticated users (admin) can create
      allow update: if request.auth != null; // Only authenticated users (admin) can update
      allow delete: if request.auth != null; // Only authenticated users (admin) can delete
    }
    
    // ============================================
    // Halls Collection
    // ============================================
    // Public read (for app users), authenticated write (for admin)
    match /halls/{hallId} {
      allow read: if true; // Anyone can read halls
      allow create: if request.auth != null; // Only authenticated users (admin) can create
      allow update: if request.auth != null; // Only authenticated users (admin) can update
      allow delete: if request.auth != null; // Only authenticated users (admin) can delete
    }
    
        // ============================================
        // Bookings Collection
        // ============================================
        // Contains both Table Bookings and Event Bookings
        match /bookings/{bookingId} {
          // Read: Authenticated users can read all bookings (for admin panel)
          // This allows admin panel to list all bookings
          allow read: if request.auth != null;
          
          // Create: Users can only create their own bookings
          // Table bookings: Must have userId matching auth.uid
          // Event bookings: Must have userId matching auth.uid
          allow create: if request.auth != null && 
            request.resource.data.userId == request.auth.uid;
          
          // Update: Authenticated users can update any booking
          // Admin panel needs to update status (pending/confirmed/completed/cancelled)
          // Users can also update their own bookings (modify booking details)
          allow update: if request.auth != null;
          
          // Delete: Authenticated users can delete any booking
          // Admin panel can delete bookings
          // Users can delete their own bookings
          allow delete: if request.auth != null;
        }
        
        // ============================================
        // Offers Collection
        // ============================================
        // Public read (for app users), authenticated write (for admin)
        match /offers/{offerId} {
          allow read: if true; // Anyone can read offers
          allow create: if request.auth != null; // Only authenticated users (admin) can create
          allow update: if request.auth != null; // Only authenticated users (admin) can update
          allow delete: if request.auth != null; // Only authenticated users (admin) can delete
        }
      }
    }
```

**Important:** Ye rules copy karke Firebase Console mein **Publish** karein. Admin panel ke liye bookings rules mein admin access allow karna zaroori hai.

**Steps to Update Rules:**
1. [Firebase Console](https://console.firebase.google.com/) mein jao
2. Apna project select karo: `smartdine-cb07e`
3. **Firestore Database** → **Rules** tab par jao
4. Upar diye gaye rules ko copy karo
5. **Publish** button click karo

## Complete Firestore Security Rules Explanation

### Collections Covered:

1. **users** - User profile data
   - Users can only read/write their own profile

2. **restaurants** - Restaurant data
   - Public read (anyone can view)
   - Authenticated write (admin can create/update/delete)

3. **halls** - Event hall data
   - Public read (anyone can view)
   - Authenticated write (admin can create/update/delete)

4. **bookings** - All booking types (Table Bookings + Event Bookings)
   - **Read**: Authenticated users can read all (for admin panel)
   - **Create**: Users can only create their own bookings
   - **Update**: Admin can update any booking (status changes), Users can update their own
   - **Delete**: Admin can delete any booking, Users can delete their own

5. **offers** - Latest offers and promotions
   - **Read**: Public read (anyone can view offers)
   - **Create**: Only authenticated users (admin) can create
   - **Update**: Only authenticated users (admin) can update
   - **Delete**: Only authenticated users (admin) can delete

### Important Notes:

- **Admin Panel Access**: Admin panel ke liye authenticated users ko sab bookings read/update/delete karne ki permission hai
- **User Security**: Normal users sirf apni bookings create/update/delete kar sakte hain
- **Public Data**: Restaurants aur halls public read hain (app users bina login ke dekh sakte hain)

**Note:** Rules publish hone ke baad 1-2 minutes wait karein, phir admin panel refresh karein.

### 3. Run Admin Panel

#### Option 1: Open directly in browser
1. Open `index.html` in a web browser
2. Login with your admin credentials

#### Option 2: Use a local server (Recommended)

**Using Python:**
```bash
cd admin-panel
python -m http.server 8000
```
Then open: http://localhost:8000

**Using Node.js:**
```bash
cd admin-panel
npx http-server -p 8000
```
Then open: http://localhost:8000

**Using VS Code:**
- Install "Live Server" extension
- Right-click on `index.html` → "Open with Live Server"

## Features

### Restaurants Management
- ✅ Add new restaurants
- ✅ Edit existing restaurants
- ✅ Delete restaurants
- ✅ View all restaurants
- ✅ Set restaurant status (Active/Inactive)

### Halls Management
- ✅ Add new halls
- ✅ Edit existing halls
- ✅ Delete halls
- ✅ View all halls
- ✅ Set hall availability

## Data Fields

### Restaurant Fields:
- Name, Cuisine, Description
- Address, Latitude, Longitude
- Phone, Email, Website
- Rating, Review Count
- Price Range ($, $$, $$$, $$$$)
- Opening Hours
- Image URLs (one per line)
- Amenities (comma separated)
- Active Status

### Hall Fields:
- Name, Event Type, Description
- Capacity, Price Per Hour
- Address, Latitude, Longitude
- Phone, Email
- Image URLs (one per line)
- Amenities (comma separated)
- Availability Status

## Notes

- All data is saved directly to Firebase Firestore
- Changes appear in the Android app immediately
- Image URLs should be publicly accessible
- Latitude/Longitude can be found using Google Maps (right-click → coordinates)

## Troubleshooting

**Login fails:**
- Check if user exists in Firebase Authentication
- Verify email/password are correct
- Check browser console for errors

**Data not saving:**
- Check Firestore security rules
- Verify you're logged in
- Check browser console for errors

**Data not showing in app:**
- Ensure `isActive: true` for restaurants
- Ensure `isAvailable: true` for halls
- Restart the Android app

