package br.com;

import br.com.view.MenuPrincipal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("PostgresPU");

        EntityManager em = emf.createEntityManager();

        Scanner scanner = new Scanner(System.in);

        try {
            MenuPrincipal menu = new MenuPrincipal(scanner, em);
            menu.iniciar();
        } finally {
            scanner.close();
            em.close();
            emf.close();
        }
    }
}