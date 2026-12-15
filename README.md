Game Tracker

1. Projekto aprašymas

	Game Tracker – tai internetinė sistema, skirta Steam žaidimų ir naudotojų profilių 
	informacijai peržiūrėti, žaidimų progresui stebėti, žaidėjų pasiekimams ir profiliams
	palyginti.
 	Projektas sukurtas naudojant Java, Spring Boot ir REST API, integruojant Steam Web API.

	Sistema leidžia:
		- Ieškoti Steam naudotojų pagal jų Steam ID ir peržiūrėti profilio informaciją.
		- Peržiūrėti naudotojo turimus žaidimus ir juose praleistą laiką.
		- Peržiūrėti žaidimų pasiekimus ir stebėti jų įvykdymo progresą.
		- Palyginti dviejų Steam naudotojų profilius, turimus žaidimus ir žaidimo laiką.
		- Peržiūrėti bendrą žaidimų statistiką.

	Komandos nariai ir atsakomybių pasiskirstymas šiame projekte:
	Vilius Vilimas - backend, steam api, Unit testai, API testai.
	Ksenija Perechrest - frontend vue, Unit testai, dokumentacija.
	Asmenys, su kuriais buvo kurta sistema:
	Agnė Gaižutytė - duomenų bazė, frontend vue.
	Austėja Talalaitė - backend, testavimas.

2. Kaip paleisti projektą ir testus

	Reikalinga aplinka ir įrankiai:
	- Java JDK 21
	- Intellij IDEA
	- Maven (Maven Wrapper)
	- MySQL duomenų bazė
	- Postman (API testams)
	
	Projekto paleidimas
	1. Atsisiųsti arba klonuoti projekto GitHub saugyklą.
		https://github.com/ViliusVilimas/GameTracker.git
	2. Atidaryti projektą naudojant IntelliJ IDEA.
	3. Prisijungti prie wamp serverio, įkelti duomenų bazę per phpMyAdmin.
	4. Atidaryti IntelliJ IDEA terminalą ir įdiegti priklausomybes:
		.\mvnw.cmd clean install
	5. Paleisti projektą per terminalą:
		.\mvnw.cmd spring-boot:run

	
	Unit testų ir padengimo ataskaitos paleidimas
	1. Atidaryti IntelliJ IDEA terminalą projekto šakniniame aplanke.
	2. Paleisti visus Unit testus:
		.\mvnw.cmd clean test
	3. Sugeneruoti JaCoCo padengimo ataskaitą:
		.\mvnw.cmd jacoco:report
	4. Atidaryti sugeneruotą ataskaitą naršyklėje:
		- rasti .../target/site/jacoco/index.html
		- open in -> browser -> pasirinkti naršyklę
	
	
	API testų paleidimas naudojant Postman
	1. Atsisiųsti ir įdiegti Postman
	2. Importuoti projekto failą testai.postman_collection.json į Postman.
	3. Įsitikinti, kad Game Tracker programa yra paleista.
	4. Atidaryti kolekciją „GameTracker API testai“.
	5. Paspausti Run ir paleisti užklausas naudojant Collection Runner.

3. GitHub Actions vykdymo rezultatai
	
	Projektui naudojamas GitHub Actions automatizavimo procesas, aprašytas faile
		.github/workflows/ci.yml.
	
	Darbo eiga automatiškai vykdoma atliekant pakeitimų įkėlimą į GitHub arba sukuriant
	Pull Request. Jos metu paleidžiami projekto testai ir atliekamas kodo padengimo ataskaitos
	generavimas.

	Paskutinio sėkmingo GitHub Actions vykdymo įrodymai:
	https://github.com/ViliusVilimas/GameTracker/actions/runs/49097850365/job/151028876388
	
		