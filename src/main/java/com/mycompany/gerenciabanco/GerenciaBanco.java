package com.mycompany.gerenciabanco;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

/**
 * Aplicacao simples de Gerencia de Banco.
 * Demonstra encapsulamento de estado (atributos privados),
 * construtor, metodos de instancia (comportamentos) e validacoes.
 */
public class GerenciaBanco {

    private String nome;
    private String sobrenome;
    private String cpf;             
    private BigDecimal saldo;

    public GerenciaBanco(String nome, String sobrenome, String cpf) {
        this.nome = formatarNome(nome);
        this.sobrenome = formatarNome(sobrenome);
        this.cpf = normalizarCpf(cpf);
        validarCpfBasico(this.cpf);
        this.saldo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public String getNomeCompleto() {
        return this.nome + " " + this.sobrenome;
    }

    public String getCpfFormatado() {
        // formata se tiver 11 dígitos
        if (cpf != null && cpf.length() == 11) {
            return cpf.substring(0,3) + "." + cpf.substring(3,6) + "." + cpf.substring(6,9) + "-" + cpf.substring(9);
        }
        return cpf;
    }

    public BigDecimal consultarSaldo() {
        return this.saldo;
    }

    public void depositar(BigDecimal valor) {
        validarValorMonetario(valor);
        this.saldo = this.saldo.add(valor);
    }

    public void sacar(BigDecimal valor) {
        validarValorMonetario(valor);
        if (this.saldo.compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para saque.");
        }
        this.saldo = this.saldo.subtract(valor);
    }

    // ======= Utilidades/validações (privadas) =======
    private static String formatarNome(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.isEmpty()) return "";
        return s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private static String normalizarCpf(String cpf) {
        if (cpf == null) return "";
        return cpf.replaceAll("\\D", "");
    }

    private static void validarCpfBasico(String cpfNum) {
        if (cpfNum.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter 11 digitos (apenas numeros).");
        }
    }

    private static BigDecimal parseValor(String entrada) {
        try {
            // aceita vírgula ou ponto como separador decimal
            String norm = entrada.trim().replace(",", ".");
            BigDecimal v = new BigDecimal(norm).setScale(2, RoundingMode.HALF_UP);
            return v;
        } catch (Exception e) {
            throw new IllegalArgumentException("Valor monetario invalido.");
        }
    }

    private static void validarValorMonetario(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo.");
        }
        if (valor.scale() > 2) {
            throw new IllegalArgumentException("Use no maximo duas casas decimais.");
        }
    }

    public static void main(String[] args) {
        //Scanner sc = new Scanner(System.in);
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("=== Bem-vindo ao GerenciaBanco ===");
            System.out.print("Informe seu NOME: ");
            String nome = sc.nextLine();
            System.out.print("Informe seu SOBRENOME: ");
            String sobrenome = sc.nextLine();
            System.out.print("Informe seu CPF (apenas numeros ou formatado): ");
            String cpf = sc.nextLine();
            GerenciaBanco conta;
            try {
                conta = new GerenciaBanco(nome, sobrenome, cpf);
            } catch (IllegalArgumentException ex) {
                System.out.println("Erro nos dados do usuario: " + ex.getMessage());
                System.out.println("Encerrando aplicacao.");
                sc.close();
                return;
            }
            System.out.println("\nConta criada para: " + conta.getNomeCompleto() + " | CPF: " + conta.getCpfFormatado());
            System.out.println("Saldo inicial: R$ " + conta.consultarSaldo());
            System.out.println();
            boolean executando = true;
            while (executando) {
                System.out.println("===== MENU =====");
                System.out.println("1 - Consultar saldo");
                System.out.println("2 - Depositar");
                System.out.println("3 - Sacar");
                System.out.println("0 - Encerrar");
                System.out.print("Escolha uma opcao: ");
                String opcao = sc.nextLine().trim();
                
                try {
                    switch (opcao) {
                        case "1":
                            System.out.println("Saldo atual: R$ " + conta.consultarSaldo());
                            break;
                            
                        case "2":
                            System.out.print("Valor do deposito: ");
                            String depStr = sc.nextLine();
                            BigDecimal dep = parseValor(depStr);
                            conta.depositar(dep);
                            System.out.println("Deposito realizado. Novo saldo: R$ " + conta.consultarSaldo());
                            break;
                            
                        case "3":
                            System.out.print("Valor do saque: ");
                            String saqStr = sc.nextLine();
                            BigDecimal saq = parseValor(saqStr);
                            conta.sacar(saq);
                            System.out.println("Saque realizado. Novo saldo: R$ " + conta.consultarSaldo());
                            break;
                            
                        case "0":
                            executando = false;
                            break;
                            
                        default:
                            System.out.println("Opcao invalida. Tente novamente.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Operacao nao realizada: " + ex.getMessage());
                }
                
                System.out.println();
            }
            System.out.println("Obrigado por utilizar o GerenciaBanco, " + conta.getNomeCompleto() + "!");
            System.out.println("Temos o prazer de telo conosco. Ate logo e volte sempre!");
            }
    }
}