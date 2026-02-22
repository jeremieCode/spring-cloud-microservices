#!/bin/bash

echo "1. Ajout de produits"

curl -X POST http://localhost:8081/produits -H "Content-Type: application/json" \
  -d '{"nom": "Ordinateur", "prix": 999.99, "quantiteDisponible": 10}'
echo ""

curl -X POST http://localhost:8081/produits -H "Content-Type: application/json" \
  -d '{"nom": "Souris", "prix": 29.99, "quantiteDisponible": 50}'
echo ""

curl -X POST http://localhost:8081/produits -H "Content-Type: application/json" \
  -d '{"nom": "Clavier", "prix": 79.99, "quantiteDisponible": 30}'
echo ""

echo "2. Liste des produits"
curl http://localhost:8081/produits | jq
echo ""

echo "3. Création d'une facture"
curl -X POST http://localhost:8084/factures -H "Content-Type: application/json" \
  -d '{"clientNom": "Jean Dupont", "produits": [{"produitId": 1, "quantite": 2}, {"produitId": 3, "quantite": 1}]}' | jq
echo ""

echo "4. Récupération de la facture"
curl http://localhost:8084/factures/1 | jq
echo ""

echo "5. Statistiques"
echo "Nombre de produits:"
curl http://localhost:8084/factures/statistiques/nombre-produits-catalogue
echo ""

echo "Valeur totale stock:"
curl http://localhost:8084/factures/statistiques/valeur-totale-stock
echo ""

echo "Produit le plus cher:"
curl http://localhost:8084/factures/statistiques/produit-plus-cher | jq
echo ""