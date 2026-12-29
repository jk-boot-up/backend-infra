title OAuth2 and OpenID Connect
sub Olga, her holiday photos, and a shop that should not know her password.
node olga 0 1 👩 Olga
node shop 1 2 📅 Calendar shop
node login 1 0 🔐 Login page
node album 2 1 🖼️ Photo album
node thief 2 2 🦹 Thief

# Here Is My Password
Olga wants a calendar with her holiday photos. The photos are in an online album. The easiest way would be to give the shop her password.
> olga shop : my password : bad
> shop album : I am Olga : bad
But then the shop can do everything that Olga can do. Look, change, and delete. For ever.
= shop : can do everything : bad
And the only way to stop it is a new password, for all her programs at once.

# Ask Olga First
So we do it in another way. The shop sends Olga to the login page of the album. There, and only there, she types her password.
> shop olga : please ask your album
> olga login : my password : ok
> login olga : may the shop see photos?
> olga login : yes : ok
The shop does not get the password. It gets a short code, and exchanges it for a token. That is a key, only for this shop.
> login shop : a code
> shop login : the code
> login shop : a token : ok
> shop album : the token
> album shop : beach, cake, dog : ok

# Only Looking
What may the shop do with this token? Only what Olga has agreed to. She said yes to looking.
> shop album : show me the photos
> album shop : here they are : ok
> shop album : delete the cake : bad
> album shop : not with this token : ok
Such a permission is called a scope. Ask for as little as you need.

# Somebody Steals the Code
The code travels through Olga's browser. What if a thief catches it there?
* thief
> login thief : the code, stolen : bad
The shop has thought of that. Before it began, it made up a secret text, and gave only its fingerprint to the login page.
> shop login : a fingerprint : ok
> thief login : the stolen code : bad
> login thief : and the secret text? : ok
The thief does not know it. And a code works only once. So the stolen one is worth nothing.
= thief : a useless code : ok

# The Wrong Door
The thief tries something else. He sends Olga a link that looks genuine, but the code should be sent to his own address.
* thief
> thief olga : a false link : bad
> olga login : is this fine? : amber
The login page has a list. The shop told it beforehand where its door is. This is not the door.
> login olga : wrong door, I refuse : ok

# The Token Runs Out
After ten minutes, the token stops working. If somebody steals it, it is soon worthless.
> shop album : the old token : amber
> album shop : it has run out : bad
But Olga should not have to log in every ten minutes. So the shop has a second key, only for getting new tokens.
> shop login : the refresh token
> login shop : a new token, a new refresh : ok
> shop album : the new token : ok
Each of these second keys works once. If an old one shows up again, something is wrong.
= login : old ones are refused : ok

# Olga Changes Her Mind
The calendar is printed. Olga goes to her album, and takes the permission back.
> olga login : not the shop any more
> shop album : the token
> album shop : no : ok
> shop login : a new one, please : amber
> login shop : no : ok
Her password is still the same, and all her other programs still work.
= olga : nothing else changes : ok

# Who Are You
Sometimes, a shop does not want any photos. It only wants to know who is there. For that, there is an addition, called Open I D Connect.
> shop login : who is it?
> login shop : a note: Olga, for this shop : ok
The note says for whom it was written. That matters. Otherwise, one shop could take your note, and use it to log in somewhere else, as you.
= shop : a note for me : ok

# What to Remember ~
Type your password in one place only. Everybody else gets a key that can do little, and ends soon.
> olga login : password, only here : ok
> login shop : a small key : ok
A token says what a program may do. The note says who you are. Do not mix them up.
> shop album : the token : ok
= shop : and a note about Olga : ok
