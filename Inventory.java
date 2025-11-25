import java.util.*;

class Produtos {
    private static int NEXT_ID = 1;
    public final int id;
    public String nome;
    public String descricao;
    public int qtdEmEstoque;
    public double precoUnitario;
    public String categoria;
    public int qtdMinima;

    public Produtos(String nome, String descricao, int qtdEmEstoque, double precoUnitario, String categoria,
            int qtdMinima) {
        this.id = NEXT_ID++;
        this.nome = nome;
        this.descricao = descricao;
        this.qtdEmEstoque = qtdEmEstoque;
        this.precoUnitario = precoUnitario;
        this.categoria = categoria;
        this.qtdMinima = qtdMinima;
    }

    public double valorEmEstoque() {
        return qtdEmEstoque * precoUnitario;
    }

    @Override
    public String toString() {
        return String.format("ID:%d | %s | %s | qtd:%d | preco:R$ %.2f | cat:%s | min:%d",
                id, nome, descricao, qtdEmEstoque, precoUnitario, categoria, qtdMinima);
    }
}

public class Inventory {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Produtos> produtos = new ArrayList<>();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            String line = safeRead();
            if (line.isEmpty())
                continue;
            int option;
            try {
                option = Integer.parseInt(line.trim());
            } catch (Exception e) {
                System.out.println("Opção inválida.");
                continue;
            }
            switch (option) {
                case 1:
                    cadastrarProduto();
                    break;
                case 2:
                    listarTodos();
                    break;
                case 3:
                    filtrarPorCategoria();
                    break;
                case 4:
                    ordenar();
                    break;
                case 5:
                    removerProduto();
                    break;
                case 6:
                    atualizarPreco();
                    break;
                case 7:
                    subtotalPorCategoria();
                    break;
                case 0:
                    running = false;
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção não reconhecida.");
                    break;
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n===== Controle de Estoque =====");
        System.out.println("1 - Cadastrar produto");
        System.out.println("2 - Listar todos");
        System.out.println("3 - Filtrar por categoria");
        System.out.println("4 - Ordenar (nome/preço/quantidade)");
        System.out.println("5 - Remover produto (por id)");
        System.out.println("6 - Atualizar preço (por id)");
        System.out.println("7 - Listagem com subtotal por categoria (valor em estoque)");
        System.out.println("0 - Sair");
        System.out.print("Escolha: ");
    }

    private static String safeRead() {
        try {
            if (!sc.hasNextLine())
                return "";
            return sc.nextLine();
        } catch (NoSuchElementException e) {
            return "";
        }
    }

    private static void cadastrarProduto() {
        System.out.print("Nome: ");
        String nome = safeRead();
        System.out.print("Descricao: ");
        String descricao = safeRead();
        System.out.print("Quantidade em estoque (int): ");
        int qtd = parseIntSafe(safeRead());
        System.out.print("Preco unitario (ex: 12.50): ");
        double preco = parseDoubleSafe(safeRead());
        System.out.print("Categoria: ");
        String categoria = safeRead();
        System.out.print("Quantidade minima (int): ");
        int qtdMin = parseIntSafe(safeRead());

        Produtos p = new Produtos(nome, descricao, qtd, preco, categoria, qtdMin);
        produtos.add(p);
        System.out.println("Produto cadastrado com ID: " + p.id);
    }

    private static void listarTodos() {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        System.out.println("Lista de produtos:");
        for (Produtos p : produtos) {
            System.out.println(p);
        }
    }

    private static void filtrarPorCategoria() {
        System.out.print("Categoria para filtrar: ");
        String cat = safeRead();
        boolean found = false;
        for (Produtos p : produtos) {
            if (p.categoria.equalsIgnoreCase(cat)) {
                if (!found)
                    System.out.println("Produtos na categoria " + cat + ":");
                System.out.println(p);
                found = true;
            }
        }
        if (!found)
            System.out.println("Nenhum produto nessa categoria.");
    }

    private static void ordenar() {
        System.out.print("Ordenar por (nome/preco/qtd): ");
        String by = safeRead().trim().toLowerCase();
        Comparator<Produtos> comp;
        switch (by) {
            case "nome":
                comp = Comparator.comparing(p -> p.nome.toLowerCase());
                break;
            case "preco":
                comp = Comparator.comparingDouble(p -> p.precoUnitario);
                break;
            case "qtd":
                comp = Comparator.comparingInt(p -> p.qtdEmEstoque);
                break;
            default:
                System.out.println("Opção de ordenação inválida.");
                return;
        }
        produtos.sort(comp);
        System.out.println("Produtos ordenados por " + by + ":");
        listarTodos();
    }

    private static void removerProduto() {
        System.out.print("Informe o ID do produto a remover: ");
        int id = parseIntSafe(safeRead());
        Produtos toRemove = null;
        for (Produtos p : produtos)
            if (p.id == id) {
                toRemove = p;
                break;
            }
        if (toRemove == null) {
            System.out.println("Produto não encontrado.");
        } else {
            produtos.remove(toRemove);
            System.out.println("Produto removido: ID " + id);
        }
    }

    private static void atualizarPreco() {
        System.out.print("Informe o ID do produto para atualizar preco: ");
        int id = parseIntSafe(safeRead());
        Produtos found = null;
        for (Produtos p : produtos)
            if (p.id == id) {
                found = p;
                break;
            }
        if (found == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        System.out.print("Novo preco unitario: ");
        double novo = parseDoubleSafe(safeRead());
        found.precoUnitario = novo;
        System.out.println("Preco atualizado.");
    }

    private static void subtotalPorCategoria() {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        Map<String, Double> subtotal = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Produtos p : produtos) {
            subtotal.putIfAbsent(p.categoria, 0.0);
            subtotal.put(p.categoria, subtotal.get(p.categoria) + p.valorEmEstoque());
        }
        double total = 0.0;
        System.out.println("Subtotais por categoria (valor em estoque):");
        for (Map.Entry<String, Double> e : subtotal.entrySet()) {
            System.out.printf("Categoria: %s -> R$ %.2f%n", e.getKey(), e.getValue());
            total += e.getValue();
        }
        System.out.printf("TOTAL GERAL: R$ %.2f%n", total);
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static double parseDoubleSafe(String s) {
        try {
            return Double.parseDouble(s.trim().replace(",", "."));
        } catch (Exception e) {
            return 0.0;
        }
    }
}
