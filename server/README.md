# שרת חסכונית

בטרמינל של Android Studio (PowerShell), מתוך התיקייה `server`:

    npm install
    $env:GEMINI_API_KEY="המפתח שלך"
    npm start

המפתח מ-Google AI Studio. לא שומרים אותו בקוד ולא מעלים ל-GitHub.

- בדיקות: `npm test`
- Postman: ייבוא `Hisconit.postman_collection.json`, ולהריץ את השרת עם `$env:AUTH_DISABLED="1"`.
- לא להריץ עם AUTH_DISABLED מחוץ לבדיקות.
- בפריסה אמיתית צריך HTTPS (למשל Cloud Run או Render) ולעדכן את SERVER_URL.
