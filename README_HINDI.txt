DIGITAL SAATHI AI — Android ऐप प्रोजेक्ट

यह Android 13 के लिए शुरुआती native Android project है।
इसमें अभी ये काम हैं:
- हिंदी में बोलकर कमांड लेना (बटन दबाने के बाद)
- हिंदी में जवाब बोलना
- समय बताना
- नमस्ते का जवाब देना
- टॉर्च चालू/बंद करना

जरूरी सच:
- यह ZIP APK नहीं है; यह APK बनाने का source project है।
- इसमें अभी 'Hey Google' जैसा हमेशा सुनने वाला wake word नहीं है।
- लॉक स्क्रीन पर सुनना, WhatsApp भेजना, कॉल करना, contacts access, सुरक्षित voice पहचान और AI इंटरनेट चैट अभी शामिल नहीं हैं।
- Speech recognition फोन की उपलब्ध Android speech service पर निर्भर है और इंटरनेट लग सकता है।
- APK बनाने के लिए GitHub Actions workflow दिया गया है; फोन के Chrome से GitHub पर repository बनाकर इस project की files upload करें। फिर Actions टैब में Build Android APK चलाएँ और Artifacts से APK डाउनलोड करें।
- APK install करते समय Android अनुमति माँगे तो केवल अपने बनाए ऐप को अनुमति दें।

फोन से GitHub build करने के सामान्य चरण:
1. github.com खोलकर अकाउंट में Sign in करें।
2. New repository बनाएँ; नाम DigitalSaathiAI रखें और Public या Private चुनें।
3. इस ZIP को फोन में Extract करें।
4. GitHub repository में Add file > Upload files चुनें। Extract किए हुए project के अंदर की सभी files/folders अपलोड करें। ध्यान दें: .github फोल्डर भी अपलोड होना चाहिए।
5. Commit changes दबाएँ।
6. Repository के Actions टैब में "Build Android APK" workflow खोलें। जरूरत हो तो Run workflow दबाएँ।
7. Build पूरा होने पर उसी run के नीचे Artifacts में DigitalSaathiAI-debug-apk डाउनलोड करें।
8. ZIP artifact खोलें; उसके अंदर app-debug.apk मिलेगा। फोन में install करें।

अगर GitHub mobile website पर hidden .github folder upload नहीं होता, तो यह workflow अपने-आप नहीं चलेगा। उस स्थिति में कंप्यूटर या किसी ऐसे Android IDE/build service की जरूरत होगी जो Gradle Android project compile कर सके।

यह शुरुआती build है, Play Store release के लिए signed release APK/AAB, privacy policy, testing और अतिरिक्त permissions का काम अलग से करना होगा।
