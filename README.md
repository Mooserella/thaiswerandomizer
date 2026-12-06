# Camla

Android-app som skickar en slumpad thailändsk bokstav som notis vid slumpade tider, så att du kan försöka komma på vad den heter innan du öppnar appen.

- **Konsonanter** (42) och **Vokaler** (28) väljs med flikarna uppe till höger. Varje sorts har ett eget urval och egna dämpade bokstäver, som finns kvar när du växlar.
- **Omvänt läge:** i stället för bokstaven visas vad ordet betyder (t.ex. "Kedja"). Försök komma på och rita bokstaven, tryck sedan Visa svar för att höra den och se hur den ser ut. Gäller även notiserna.

- **Ordträning:** knappen "Träna ord med urvalet" ger ett slumpat vardagsord som bara är skrivet med bokstäver ur urvalet (inte nödvändigtvis alla). Du ser thai-ordet eller, i omvänt läge, den svenska betydelsen. Visa svar visar den andra sidan och läser upp ordet med telefonens thailändska talsyntes (appen frågar om rösten behöver installeras). Finns inget ord som passar är knappen avstängd. Kryssrutan "Med tonmarkörer i orden" styr om ord med tonmarkörer (่ ้ ๊ ๋) får vara med; den är av från början. Orden ligger i `app/src/main/assets/words.txt`, och `python3 tools/check_words.py` kontrollerar listan.

Tryck en gång på en bokstav för att lägga till den, en gång till för att dämpa den (den kommer då upp mer sällan) och en tredje gång för att ta bort den. Knappen "Vanligaste" lägger till de vanligaste bokstäverna i den valda sorten (20 konsonanter som täcker ca 91 % av all thai-text, resp. 12 vokaler att börja med) utan att ta bort något annat ur urvalet. Reglaget "Dämpade bokstäver" styr hur ofta de dämpade kommer upp. Där väljer du också tidsfönster och antal notiser per dag.

Bygget görs av GitHub Actions och publiceras under Releases › Latest build.
