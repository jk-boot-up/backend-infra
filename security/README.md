# Security

Who may do what, and where the secrets are kept.

- [Keycloak](keycloak/): Keycloak is the reception desk for all your programs: people log in there once, and every program gets a pass it can check.
- [HashiCorp Vault](vault/): Vault keeps the secrets of your programs: passwords, keys and tokens. It writes down who took what, and it prefers keys that stop working by themselves.
- [JWT](jwt/): A JSON Web Token is a small pass that carries its own facts and a stamp, so that a service can check it without asking anybody.
- [OAuth2 and OpenID Connect](oauth2/): OAuth2 lets a program use something that belongs to you, without ever seeing your password. OpenID Connect adds a note that says who you are.
- [Mutual TLS](mutual-tls/): With TLS, nobody can listen, and you know whom you are calling. With mutual TLS, the other side knows who is calling, too.
