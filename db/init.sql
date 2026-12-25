CREATE TABLE IF NOT EXISTS livres (
    isbn TEXT PRIMARY KEY,
    titre TEXT NOT NULL,
    exemplaires INT NOT NULL CHECK (exemplaires >= 0)
);

CREATE TABLE IF NOT EXISTS emprunts (
    id SERIAL PRIMARY KEY,
    isbn TEXT NOT NULL REFERENCES livres(isbn),
    emprunteur TEXT NOT NULL,
    date_emprunt TIMESTAMP NOT NULL DEFAULT NOW(),
    date_retour TIMESTAMP
);

INSERT INTO livres (isbn, titre, exemplaires) VALUES
    ('978-1', 'DevOps Pratique', 3),
    ('978-2', 'Docker en Production', 2),
    ('978-3', 'CI/CD Moderne', 4)
ON CONFLICT DO NOTHING;