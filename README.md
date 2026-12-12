# Course automobile – Partie 1

Compiler : javac -encoding UTF-8 *.java

Lancer le menu : java Main

Mode automatique : java Main --auto

## Partie 2 – Programmation concurrente

    javac -encoding UTF-8 *.java
    
    java MainConcurrent          # un thread par voiture
    
    java MainConcurrent pool     # pool fixe de 3 threads
    
    java MainConcurrent pool10   # 10 voitures, pool de 3 threads
