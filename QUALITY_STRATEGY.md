QUALITY STRATEGY - GameTracker (Steam API)

1. Rizika remtas testavimas (Risk-Based Testing)
	Testavimo metu daugiausia dėmesio skiriama trims sistemos dalims, kurių netinkamas
	veikimas galėtų labiausiai paveikti sistemos funcionalumą ir naudotojų patirtį:
	
	1. Vartotojų registracija ir autentifikacija
	Rizika: netinkamas registracijos/prisijungimo veikimas gali neleisti naudotojams pasiekti
		sistemos.
	Testavimas:
		- Tikrinama sėkminga naujo vartotojo registracija.
		- Tikrinama registracija naudojant jau egzistuojantį vartotojo vardą.
		- Tikrinamas prisijungimas su teisingais ir neteisingais duomenimis.
		- Tikrinamas neegzistuojančio vartotojo paieškos rezultatas.
		- Tikrinami HTTP atsakymo kodai ir grąžinamų duomenų struktūra.
	
	2. Steam API integracija
	Rizika: kadangi sistema priklauso nuo išorinės Steam API, netinkamas užklausų apdorojimas,
		neteisingi Steam ID gali trikdyti naudotojų ir jų profelių duomenų gavimą.
	Testavimas:
		- Tikrinamas Steam žaidėjo profilio gavimas.
		- Tikrinamas žaidėjo paieškos veikimas, kai trūksta Steam ID.
		- Tikrinamai atvejai, kai žaidėjo duomenys nerandami arba įvyksta klaida.
		- Tikrinamas Steam profilio susiejimas ir užklausos be privalomo Steam ID.
	
	3. Žaidimų duomenų gavimas
	Rizika: netinkamai gaunami arba apdorojami žaidimų ir pasiekimų duomenys gali pateikti
 		netikslią informaciją apie naudotojo žaidimų biblioteką, žaidimo laiką ar pasiekimus.
	Testavimas:
		- Tikrinamas naudotojo turimų žaidimų sąrašo gavimas.
		- Tikrinamas neseniai žaistų žaidimų sąrašo gavimas.
		- Tikrinamas globalių ir vartotojų pasiekimų gavimas.
		- Tikrinami atvejai, kai žaidimų duomenys nerandami arba įvyksta klaida.

2. Testų piramidė
	Projekte naudojami Unit testai ir API testai.

	1. Unit testai
		Unit testai naudojami atskiriems sistemos komponentams tikrinti izoliuotai,
		imituojant jų priklausomybes naudojant Mockito.
		
		User Controller Tests

		RegisterTests
		register_Success_ReturnsCreated() - Jei registracija pavyko, turėtų būti grąžintas statusas „CREATED“
		register_UsernameExists_ReturnsConflict() - Jei vartotojo vardas jau egzistuoja, turėtų grąžinti statusą „CONFLICT“
		register_UnexpectedException_ReturnsServerError() - Jei įvyksta netikėta išimtis, turėtų būti grąžinta INTERNAL_SERVER_ERROR

		LoginTests
		login_ValidCredentials_ReturnsOkWithUserInfo() - Sėkmingai prisijungus turėtų būti grąžintas „OK“ su vartotojo informacija
		login_InvalidCredentials_ReturnsUnauthorized() - Jei prisijungimo duomenys neteisingi, turėtų būti grąžintas pranešimas „UNAUTHORIZED“
		login_Exception_ReturnsServerError() - Jei prisijungimo metu kyla išimtis, turėtų būti grąžinta INTERNAL_SERVER_ERROR

		GetUserInfoTests
		getUserInfo_UserExists_ReturnsOkWithInfo() - Jei vartotojas egzistuoja, turėtų grąžinti „OK“ su vartotojo informacija
		getUserInfo_UserNotFound_ReturnsNotFound() - Jei vartotojo nėra, turėtų grąžinti NOT_FOUND

		LinkSteamProfileTests
		linkSteamProfile_Success_ReturnsOk() - Jei „Steam“ profilis susietas sėkmingai, turėtų būti grąžintas „OK“
		linkSteamProfile_Failure_ReturnsServerError() - Jei susiejimas nepavyksta, turėtų būti grąžinta klaida „INTERNAL_SERVER_ERROR“

		GetSteamUserTests
		getSteamUser_UserExists_ReturnsOk() - Jei bus rasti „Steam“ vartotojo duomenys, turėtų grąžinti „OK“
		getSteamUser_UserNotFound_ReturnsNotFound() - Jei „Steam“ vartotojo nėra, turėtų būti grąžintas NOT_FOUND

		GetOwnedGamesTests
		getOwnedGames_Success_ReturnsOkWithGames() - Turėtų grąžinti „OK“ su žaidimų sąrašu
		getOwnedGames_NoGames_ReturnsOkWithEmptyList() - Jei žaidėjų sąrašas tuščias, turėtų grąžinti „OK“
		getOwnedGames_Exception_ReturnsServerError() - Išimtinio atvejo atveju turėtų grąžinti INTERNAL_SERVER_ERROR

		HypermediaResponseTests
		hypermediaResponse_StoresDataAndLinks() - Turėtų teisingai saugoti duomenis ir nuorodas

		ApiErrorTests
		apiError_StoresErrorMessage() - Turėtų teisingai išsaugoti klaidos pranešimą

		ApiMessageTests
		apiMessage_StoresMessage() - Turėtų teisingai išsaugoti pranešimą

		
		Steam API Controller Tests

		PlayerTests
		getPlayerProfile_ValidSteamId_ReturnsOk() - Jei Steam ID galiojantis ir žaidėjas egzistuoja, turėtų grąžinti „OK“
		getPlayerProfile_NullSteamId_ReturnsBadRequest() - Jei Steam ID yra null, turėtų grąžinti „BAD_REQUEST“
		getPlayerProfile_EmptySteamId_ReturnsBadRequest() - Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“
		getPlayerProfile_PlayerNotFound_ReturnsNotFound() - Jei Steam profilis nerastas, turėtų grąžinti „NOT_FOUND“
		getPlayerProfile_ServiceThrowsException_ReturnsServerError() - Jei įvyksta klaida gaunant Steam profilio duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“

		OwnedGamesTests
		getOwnedGames_Sucess_ReturnsOK() - Jei Steam ID yra galiojatis ir žaidimai egzistuoja, turėtų gražinti „OK“
		getOwnedGames_NullSteamId_ReturnsBadRequest() - Jei Steam ID null, turėtų grąžinti „BAD_REQUEST“
		getOwnedGames_EmptySteamId_ReturnsBadRequest() - Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“
		getOwnedGames_NoGamesFound_ReturnsNotFound() - Jei Steam žaidimų duomenys nerasti, turėtų grąžinti „NOT_FOUND“
		getOwnedGames_Exception_ReturnsServerError() - Jei įvyksta klaida gaunant žaidimų duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“

		RecentGamesTests
		getRecentlyPlayedGames_ValidSteamId_ReturnsOk() - Jei Steam ID galiojantis ir žaidėjas egzistuoja, turėtų grąžinti „OK“
		getRecentlyPlayedGames_NullSteamId_ReturnsBadRequest() - Jei Steam ID null, turėtų grąžinti „BAD_REQUEST“
		getRecentlyPlayedGames_EmptySteamId_ReturnsBadRequest() - Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“
		getRecentlyPlayedGames_NoGamesFound_ReturnsNotFound() - Jei Steam žaidimų duomenys nerasti, turėtų grąžinti „NOT_FOUND“
		getRecentlyPlayedGames_Exception_ReturnsServerError() - Jei įvyksta klaida gaunant žaidimų duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“

		GlobalAchievementsTests
		getGlobalAchievements_ValidAppId_ReturnsOk() - Jei App ID galiojantis ir pasiekimų duomenys egzistuoja, turėtų grąžinti „OK“

		UserAchievementsTests
		getUserAchievements_ValidParameters_ReturnsOk() - Jei App ID ir Steam ID galiojantys, turėtų grąžinti „OK“

	2. API testai
		API testai naudojami REST API galiniams taškams tikrinti siunčiant realias HTTP
		užklausas į veikiančią sistemą (naudojant Postman).

		01 - Registruoti naują vartotoją (Sėkmės atvejis) - Patikrinama, ar naujo vartotojo registracija sėkminga ir ar grąžinamas tinkamas atsakymas su HATEOAS nuorodomis.
		02 - Registruoti pasikartojantį vartotojo vardą (409 Konfliktas) - Patikrinama, ar registruojant jau egzistuojantį vartotojo vardą grąžinama klaida „CONFLICT“.
		03 - Prisijungti su teisingais duomenimis (200 OK) - Patikrinama, ar su teisingais prisijungimo duomenimis vartotojas sėkmingai prisijungia ir gauna savo duomenis bei nuorodas.
		04 - Prisijungti su neteisingais duomenimis (401 Neautorizuota) - Patikrinama, ar su neteisingais prisijungimo duomenimis grąžinama klaida „UNAUTHORIZED“.
		05 - Gauti neegzistuojantį vartotoją (404 Nerasta) - Patikrinama, ar ieškant neegzistuojančio vartotojo grąžinama klaida „NOT FOUND“.
		06 - Susieti Steam profilį (200 OK + HATEOAS) - Patikrinama, ar Steam profilis sėkmingai susiejamas ir atsakyme pateikiamos HATEOAS nuorodos.
		07 - Steam žaidėjas be steamId (400 Blogas prašymas) - Patikrinama, ar nepateikus Steam ID grąžinama klaida „BAD REQUEST“.
		08 - SteamSpy Top 100 (200 OK + Šablono nuoroda) - Patikrinama, ar sėkmingai gaunamas populiariausių Steam žaidimų sąrašas ir pateikiama nuoroda į žaidimo informacijos šabloną.
		09 - SteamSpy žanras be name (400 Blogas prašymas) - Patikrinama, ar nepateikus žanro pavadinimo grąžinama klaida „BAD REQUEST“.		