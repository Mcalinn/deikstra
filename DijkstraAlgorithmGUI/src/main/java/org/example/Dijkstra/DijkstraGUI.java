package org.example.Dijkstra;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Map;

public class DijkstraGUI extends JFrame {

    // Модель графа
    private final Graph graph = new Graph();

    // Компоненты для работы с вершинами
    private final DefaultListModel<String> vertexListModel = new DefaultListModel<>();
    private final JList<String> vertexList = new JList<>(vertexListModel);

    // Компоненты для работы с ребрами (храним объекты Edge)
    private final DefaultListModel<Edge> edgeListModel = new DefaultListModel<>();
    private final JList<Edge> edgeList = new JList<>(edgeListModel);

    // Компоненты для выбора вершин из списка
    private JComboBox<String> startVertexComboBox;
    private JComboBox<String> edgeSourceComboBox;
    private JComboBox<String> edgeDestComboBox;

    // Компонент для отображения результатов алгоритма Дейкстры
    private JTextArea resultArea;

    public DijkstraGUI() {
        super("Алгоритм Дейкстры");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);

        initMenu();
        initUI();
    }

    // Инициализация меню с пунктами «Выход» и «Об авторах»
    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Алгоритм Дейкстры\nПрограмма разработана студентами 1 курса ПИНЖ 2024.\nАвторы:\nДоцент кафедры ПОВТАС, к.т.н., доцент Щудро И.А.\nГоловченко Кирилл\nГерман Рогов\nАнтон Ромашкин",
                "О программе",
                JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // Инициализация графического интерфейса
    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Панель ввода данных (вершины и ребра)
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.add(createVertexPanel());
        inputPanel.add(createEdgePanel());

        // Панель для запуска алгоритма Дейкстры
        JPanel dijkstraPanel = createDijkstraPanel();

        // Панель отображения результатов
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Результаты"));
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        resultScrollPane.setPreferredSize(new Dimension(580, 200));
        resultPanel.add(resultScrollPane, BorderLayout.CENTER);

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(dijkstraPanel, BorderLayout.CENTER);
        mainPanel.add(resultPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Панель для работы с вершинами (добавление и удаление)
    private JPanel createVertexPanel() {
        JPanel vertexPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        vertexPanel.setBorder(new TitledBorder("Вершины графа"));

        JTextField vertexField = new JTextField(10);
        JButton addVertexBtn = new JButton("Добавить вершину");
        addVertexBtn.addActionListener(e -> {
            String vertexName = vertexField.getText().trim();
            if (!vertexName.isEmpty()) {
                if (!graph.containsVertex(vertexName)) {
                    graph.addVertex(vertexName);
                    vertexListModel.addElement(vertexName);
                    // Добавляем новую вершину во все комбобоксы
                    startVertexComboBox.addItem(vertexName);
                    edgeSourceComboBox.addItem(vertexName);
                    edgeDestComboBox.addItem(vertexName);
                    vertexField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Вершина с таким именем уже существует.",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        vertexPanel.add(new JLabel("Имя вершины:"));
        vertexPanel.add(vertexField);
        vertexPanel.add(addVertexBtn);

        // Кнопка удаления выбранной вершины
        JButton removeVertexBtn = new JButton("Удалить выбранную вершину");
        removeVertexBtn.addActionListener(e -> {
            String selectedVertex = vertexList.getSelectedValue();
            if (selectedVertex == null) {
                JOptionPane.showMessageDialog(this,
                        "Выберите вершину для удаления.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            graph.removeVertex(selectedVertex);
            vertexListModel.removeElement(selectedVertex);
            // Удаляем вершину из всех комбобоксов
            startVertexComboBox.removeItem(selectedVertex);
            edgeSourceComboBox.removeItem(selectedVertex);
            edgeDestComboBox.removeItem(selectedVertex);
            updateEdgeListModel();
        });
        vertexPanel.add(removeVertexBtn);

        JScrollPane vertexScrollPane = new JScrollPane(vertexList);
        vertexScrollPane.setPreferredSize(new Dimension(200, 100));
        vertexPanel.add(vertexScrollPane);
        return vertexPanel;
    }

    // Панель для работы с рёбрами (добавление и удаление)
    private JPanel createEdgePanel() {
        JPanel edgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        edgePanel.setBorder(new TitledBorder("Рёбра графа"));

        // Используем JComboBox для выбора источника и назначения
        edgeSourceComboBox = new JComboBox<>();
        edgeDestComboBox = new JComboBox<>();
        JTextField weightField = new JTextField(5);

        JButton addEdgeBtn = new JButton("Добавить ребро");
        addEdgeBtn.addActionListener(e -> {
            String source = (String) edgeSourceComboBox.getSelectedItem();
            String dest = (String) edgeDestComboBox.getSelectedItem();
            String weightText = weightField.getText().trim();
            if (source == null || dest == null || weightText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Выберите источник, назначение и укажите вес ребра.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int weight;
            try {
                weight = Integer.parseInt(weightText);
                if (weight < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Вес ребра должен быть неотрицательным.",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Вес ребра должен быть числом.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!graph.containsVertex(source) || !graph.containsVertex(dest)) {
                JOptionPane.showMessageDialog(this,
                        "Обе вершины должны быть добавлены.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            graph.addEdge(source, dest, weight);
            edgeListModel.addElement(new Edge(source, dest, weight));
            weightField.setText("");
        });
        edgePanel.add(new JLabel("Источник:"));
        edgePanel.add(edgeSourceComboBox);
        edgePanel.add(new JLabel("Назначение:"));
        edgePanel.add(edgeDestComboBox);
        edgePanel.add(new JLabel("Вес:"));
        edgePanel.add(weightField);
        edgePanel.add(addEdgeBtn);

        // Кнопка удаления выбранного ребра
        JButton removeEdgeBtn = new JButton("Удалить выбранное ребро");
        removeEdgeBtn.addActionListener(e -> {
            Edge selectedEdge = edgeList.getSelectedValue();
            if (selectedEdge == null) {
                JOptionPane.showMessageDialog(this,
                        "Выберите ребро для удаления.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            graph.removeEdge(selectedEdge.getSource(), selectedEdge.getDest(), selectedEdge.getWeight());
            edgeListModel.removeElement(selectedEdge);
        });
        edgePanel.add(removeEdgeBtn);

        JScrollPane edgeScrollPane = new JScrollPane(edgeList);
        edgeScrollPane.setPreferredSize(new Dimension(300, 100));
        edgePanel.add(edgeScrollPane);
        return edgePanel;
    }

    // Панель для запуска алгоритма Дейкстры
    private JPanel createDijkstraPanel() {
        JPanel dijkstraPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dijkstraPanel.setBorder(BorderFactory.createTitledBorder("Алгоритм Дейкстры"));

        startVertexComboBox = new JComboBox<>();
        JButton computeBtn = new JButton("Вычислить кратчайшие пути");
        computeBtn.addActionListener(e -> {
            String startVertex = (String) startVertexComboBox.getSelectedItem();
            if (startVertex == null) {
                JOptionPane.showMessageDialog(this,
                        "Добавьте вершины и выберите начальную вершину.",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new SwingWorker<Map<String, Integer>, Void>() {
                @Override
                protected Map<String, Integer> doInBackground() {
                    return graph.dijkstra(startVertex);
                }

                @Override
                protected void done() {
                    try {
                        Map<String, Integer> distances = get();
                        StringBuilder sb = new StringBuilder();
                        sb.append("Кратчайшие пути от вершины ").append(startVertex).append(":\n");
                        distances.forEach((vertex, dist) -> sb.append(vertex)
                                .append(": ")
                                .append(dist == Integer.MAX_VALUE ? "нет пути" : dist)
                                .append("\n"));
                        resultArea.setText(sb.toString());
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }.execute();
        });
        dijkstraPanel.add(new JLabel("Начальная вершина:"));
        dijkstraPanel.add(startVertexComboBox);
        dijkstraPanel.add(computeBtn);
        return dijkstraPanel;
    }

    // Обновление модели списка рёбер (после удаления вершины)
    private void updateEdgeListModel() {
        edgeListModel.clear();
        for (Edge edge : graph.getEdges()) {
            edgeListModel.addElement(edge);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DijkstraGUI().setVisible(true));
    }
}
