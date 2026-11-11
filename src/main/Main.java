package main;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.*;
import java.text.*;
import java.util.*;

public class Main extends JFrame implements ActionListener, ListSelectionListener {

    Locale[] locales = { new Locale("ru", "RU"), new Locale("en", "US"), new Locale("de", "DE") };
    String[] langNames = { "Русский (RU)", "English (US)", "Deutsch (DE)" };
    int lang = 0;
    String[] titles = { "Награждение победителей олимпиады", "Olympiad winners awards", "Preisverleihung der Olympiade" };
    String[] congrTitles = { "Поздравитель", "Congratulator", "Gratulant" };
    String[] giftTitles = { "Подарок (можно выбрать несколько)", "Gift (multiple choice)", "Geschenk (Mehrfachauswahl)" };
    String[] concertTitles = { "Концерт", "Concert", "Konzert" };
    String[] clientTitles = { "Постоянный клиент", "Regular customer", "Stammkunde" };
    String[] yesText = { "Да", "Yes", "Ja" };
    String[] noText = { "Нет", "No", "Nein" };
    String[] costText = { "Стоимость: ", "Cost: ", "Kosten: " };
    String[] saveText = { "Сохранить заказ в файл", "Save order to file", "Bestellung speichern" };
    String[] savedText = { "Заказ сохранён в order.txt", "Order saved to order.txt", "Bestellung in order.txt gespeichert" };
    String[] errorText = { "Ошибка записи в файл", "File write error", "Fehler beim Schreiben" };
    String[] money = { " руб.", " EUR", " EUR" };

    String[][] congrNames = {
        { "Дед Мороз", "Клоун", "Мэр города" },
        { "Santa Claus", "Clown", "City mayor" },
        { "Weihnachtsmann", "Clown", "Buergermeister" }
    };
    int[] congrPrices = { 500, 300, 700 };

    String[][][] giftNames = {
        {
            { "Кубок", "Книга", "Медаль", "Мешок конфет" },
            { "Книга", "Воздушные шары" },
            { "Кубок", "Медаль", "Грамота" }
        },
        {
            { "Cup", "Book", "Medal", "Bag of sweets" },
            { "Book", "Balloons" },
            { "Cup", "Medal", "Certificate" }
        },
        {
            { "Pokal", "Buch", "Medaille", "Suessigkeiten" },
            { "Buch", "Luftballons" },
            { "Pokal", "Medaille", "Urkunde" }
        }
    };
    int[][] giftPrices = {
        { 400, 150, 250, 100 },
        { 150, 80 },
        { 400, 250, 50 }
    };
    int concertPrice = 1000;

    boolean[][] giftChosen = new boolean[3][4];

    int[] rowCongr = new int[10];
    int[] rowGift = new int[10];
    int rowCount = 0;
    boolean updating = false;

    JComboBox<String> langBox = new JComboBox<String>(langNames);
    JLabel dateLong = new JLabel();
    JLabel dateShort = new JLabel();

    JPanel congrPanel = new JPanel(new GridLayout(1, 3));
    JPanel giftPanel = new JPanel(new BorderLayout());
    JPanel concertPanel = new JPanel(new GridLayout(1, 2));
    JPanel clientPanel = new JPanel(new GridLayout(1, 2));

    JCheckBox[] congrBoxes = new JCheckBox[3];

    DefaultListModel<String> giftModel = new DefaultListModel<String>();
    JList<String> giftList = new JList<String>(giftModel);

    JRadioButton concertYes = new JRadioButton();
    JRadioButton concertNo = new JRadioButton();
    JRadioButton clientYes = new JRadioButton();
    JRadioButton clientNo = new JRadioButton();

    JLabel costLabel = new JLabel();
    JLabel statusLabel = new JLabel(" ");
    JButton saveButton = new JButton();

    double total = 0;

    public Main() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(10, 1));

        for (int i = 0; i < 3; i++) {
            congrBoxes[i] = new JCheckBox();
            congrBoxes[i].addActionListener(this);
            congrPanel.add(congrBoxes[i]);
        }

        giftList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        giftList.addListSelectionListener(this);
        giftPanel.add(new JScrollPane(giftList), BorderLayout.CENTER);

        ButtonGroup concertGroup = new ButtonGroup();
        concertGroup.add(concertYes);
        concertGroup.add(concertNo);
        concertNo.setSelected(true);
        concertYes.addActionListener(this);
        concertNo.addActionListener(this);
        concertPanel.add(concertYes);
        concertPanel.add(concertNo);

        ButtonGroup clientGroup = new ButtonGroup();
        clientGroup.add(clientYes);
        clientGroup.add(clientNo);
        clientNo.setSelected(true);
        clientYes.addActionListener(this);
        clientNo.addActionListener(this);
        clientPanel.add(clientYes);
        clientPanel.add(clientNo);

        langBox.addActionListener(this);
        saveButton.addActionListener(this);

        add(langBox);
        add(dateLong);
        add(dateShort);
        add(congrPanel);
        add(giftPanel);
        add(concertPanel);
        add(clientPanel);
        add(costLabel);
        add(saveButton);
        add(statusLabel);

        setTexts();
        fillGiftList();
        countCost();
        updateTime();

        javax.swing.Timer timer = new javax.swing.Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateTime();
            }
        });
        timer.start();

        setSize(480, 700);
        setVisible(true);
    }

    void setTexts() {
        setTitle(titles[lang]);
        congrPanel.setBorder(BorderFactory.createTitledBorder(congrTitles[lang]));
        giftPanel.setBorder(BorderFactory.createTitledBorder(giftTitles[lang]));
        concertPanel.setBorder(BorderFactory.createTitledBorder(concertTitles[lang]));
        clientPanel.setBorder(BorderFactory.createTitledBorder(clientTitles[lang]));

        for (int i = 0; i < 3; i++) {
            congrBoxes[i].setText(congrNames[lang][i]);
        }

        concertYes.setText(yesText[lang]);
        concertNo.setText(noText[lang]);
        clientYes.setText(yesText[lang]);
        clientNo.setText(noText[lang]);
        saveButton.setText(saveText[lang]);
    }

    void fillGiftList() {
        updating = true;
        giftModel.clear();
        rowCount = 0;
        for (int i = 0; i < 3; i++) {
            if (congrBoxes[i].isSelected()) {
                for (int j = 0; j < giftNames[lang][i].length; j++) {
                    giftModel.addElement(congrNames[lang][i] + ": " + giftNames[lang][i][j]);
                    rowCongr[rowCount] = i;
                    rowGift[rowCount] = j;
                    rowCount++;
                }
            }
        }
        giftList.clearSelection();
        for (int r = 0; r < rowCount; r++) {
            if (giftChosen[rowCongr[r]][rowGift[r]]) {
                giftList.addSelectionInterval(r, r);
            }
        }
        updating = false;
    }

    public void valueChanged(ListSelectionEvent e) {
        if (updating) {
            return;
        }
        for (int r = 0; r < rowCount; r++) {
            giftChosen[rowCongr[r]][rowGift[r]] = giftList.isSelectedIndex(r);
        }
        countCost();
    }

    void updateTime() {
        Date now = new Date();
        DateFormat longFormat = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG, locales[lang]);
        DateFormat shortFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locales[lang]);
        dateLong.setText(longFormat.format(now));
        dateShort.setText(shortFormat.format(now));
    }

    void countCost() {
        total = 0;
        for (int i = 0; i < 3; i++) {
            if (congrBoxes[i].isSelected()) {
                total = total + congrPrices[i];
                for (int j = 0; j < giftNames[lang][i].length; j++) {
                    if (giftChosen[i][j]) {
                        total = total + giftPrices[i][j];
                    }
                }
            }
        }
        if (concertYes.isSelected()) {
            total = total + concertPrice;
        }
        if (clientYes.isSelected()) {
            total = total * 0.9;
        }
        showCost();
    }

    void showCost() {
        NumberFormat nf = NumberFormat.getNumberInstance(locales[lang]);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        costLabel.setText(costText[lang] + nf.format(total) + money[lang]);
    }

    void saveOrder() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter("order.txt", StandardCharsets.UTF_8));

            out.println(titles[lang]);
            out.println(DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG, locales[lang]).format(new Date()));
            out.println();

            out.println(congrTitles[lang] + ":");
            for (int i = 0; i < 3; i++) {
                if (congrBoxes[i].isSelected()) {
                    out.println("  " + congrNames[lang][i]);
                    for (int j = 0; j < giftNames[lang][i].length; j++) {
                        if (giftChosen[i][j]) {
                            out.println("    - " + giftNames[lang][i][j]);
                        }
                    }
                }
            }

            if (concertYes.isSelected()) {
                out.println(concertTitles[lang] + ": " + yesText[lang]);
            } else {
                out.println(concertTitles[lang] + ": " + noText[lang]);
            }

            if (clientYes.isSelected()) {
                out.println(clientTitles[lang] + ": " + yesText[lang] + " (-10%)");
            } else {
                out.println(clientTitles[lang] + ": " + noText[lang]);
            }

            out.println(costLabel.getText());
            out.close();

            statusLabel.setText(savedText[lang]);
        } catch (IOException e) {
            statusLabel.setText(errorText[lang]);
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == langBox) {
            lang = langBox.getSelectedIndex();
            setTexts();
            fillGiftList();
            updateTime();
            showCost();
            statusLabel.setText(" ");
        } else if (source == saveButton) {
            saveOrder();
        } else {
            fillGiftList();
            countCost();
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
