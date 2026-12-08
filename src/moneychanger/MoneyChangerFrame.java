package moneychanger;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

// 11장 실습문제 1 - 동전 교환기(Money Changer)
// 금액을 입력하면 오만원권부터 1원까지 가장 큰 액수 순으로 분할하여 개수를 출력한다.
public class MoneyChangerFrame extends JFrame {

    public MoneyChangerFrame() {
        setTitle("Money Changer - 윤효연 21011189"); // 제목표시줄에 이름·학번 표시
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new MyPanel());

        setSize(520, 430);
        setVisible(true);
    }

    private static final long MAX_MONEY = 1_000_000_000L; // 입력 가능한 최대 금액(10억). 초과 시 자동 보정

    class MyPanel extends JPanel {
        private int[] unit = {50000, 10000, 1000, 500, 100, 50, 10, 1};       // 환산할 돈의 종류
        private String[] text = {"오만원", "만원", "천원", "500원",
                                 "100원", "50원", "10원", "1원"};              // 환산할 돈의 이름(레이블)
        private boolean[] isCoin = {false, false, false, true, true, true, true, true}; // 지폐/동전 구분
        private int[] stock = {2, 5, 10, 10, 20, 20, 30, 50};                 // 권종별 보유 재고(재고 제한 모드에서 사용)

        private JTextField source;                     // 금액이 입력될 텍스트 필드
        private JTextField[] tf = new JTextField[8];    // 환산된 개수가 출력될 텍스트필드
        private JLabel[] won = new JLabel[8];           // 권종별 소계 금액 레이블
        private JTextField[] stockTf = new JTextField[8]; // 권종별 보유 재고(수정 가능) 입력필드
        private JLabel status;                          // 안내/합계/오류 메시지 레이블
        private JCheckBox limitBox;                   // 재고 제한 모드 on/off

        private final Color ONCOLOR = new Color(0, 90, 200);     // 개수가 1 이상인 권종 글자색
        private final Color OFFCOLOR = new Color(170, 170, 170);  // 개수가 0인 권종 글자색
        private boolean adjusting = false;            // source 자동 포맷 시 리스너 재진입 방지

        public MyPanel() {
            setBackground(Color.YELLOW); // 패널의 배경색 설정 (노란색)
            setLayout(null);             // 패널의 배치관리자 제거(절대 위치 배치)

            // 금액 레이블
            JLabel la = new JLabel("금액");
            la.setHorizontalAlignment(JLabel.RIGHT);
            la.setSize(45, 24);
            la.setLocation(15, 15);
            add(la); // 레이블 la를 패널에 추가하기

            // 금액을 입력하는 JTextField (숫자·콤마만 입력 허용 → 문자 입력 자체를 차단)
            source = new JTextField(30);
            source.setSize(165, 24);
            source.setLocation(65, 15);
            ((AbstractDocument) source.getDocument()).setDocumentFilter(new DigitFilter(true));
            add(source);

            // 계산 버튼
            JButton calcBtn = new JButton("계산");
            calcBtn.setSize(60, 24);
            calcBtn.setLocation(240, 15);
            add(calcBtn);

            // 초기화 버튼
            JButton clearBtn = new JButton("초기화");
            clearBtn.setSize(70, 24);
            clearBtn.setLocation(305, 15);
            add(clearBtn);

            // 재고 제한 모드 체크박스
            limitBox = new JCheckBox("재고 제한");
            limitBox.setBackground(Color.YELLOW);
            limitBox.setSize(110, 24);
            limitBox.setLocation(385, 15);
            add(limitBox);

            // 보유 재고 열 안내 레이블
            JLabel stockTitle = new JLabel("보유 재고(수정 가능)");
            stockTitle.setHorizontalAlignment(JLabel.CENTER);
            stockTitle.setSize(150, 20);
            stockTitle.setLocation(315, 40);
            add(stockTitle);

            // 계산된 액수별 돈의 갯수 + 소계 금액 + 보유 재고
            for (int i = 0; i < text.length; i++) {
                int y = 64 + i * 28;

                la = new JLabel(text[i]);
                la.setHorizontalAlignment(JLabel.RIGHT);
                la.setSize(55, 24);
                la.setLocation(15, y);
                add(la);

                tf[i] = new JTextField(30);
                tf[i].setHorizontalAlignment(JTextField.CENTER);
                tf[i].setEditable(false); // 결과 전용
                tf[i].setSize(70, 24);
                tf[i].setLocation(80, y);
                add(tf[i]);

                JLabel gae = new JLabel("개");
                gae.setSize(18, 24);
                gae.setLocation(156, y);
                add(gae);

                // 권종별 소계 금액 레이블
                won[i] = new JLabel("");
                won[i].setHorizontalAlignment(JLabel.RIGHT);
                won[i].setSize(120, 24);
                won[i].setLocation(180, y);
                add(won[i]);

                // 권종별 보유 재고(수정 가능) 입력필드
                stockTf[i] = new JTextField(String.valueOf(stock[i]));
                stockTf[i].setHorizontalAlignment(JTextField.CENTER);
                stockTf[i].setToolTipText("보유 재고 (숫자만 입력, 수정 가능)");
                stockTf[i].setEnabled(false); // 재고 제한 모드일 때만 활성화
                stockTf[i].setSize(60, 24);
                stockTf[i].setLocation(330, y);
                ((AbstractDocument) stockTf[i].getDocument()).setDocumentFilter(new DigitFilter(false));
                add(stockTf[i]);

                JLabel gae2 = new JLabel("개");
                gae2.setSize(18, 24);
                gae2.setLocation(394, y);
                add(gae2);

                // 재고를 수정하면 즉시 다시 계산
                stockTf[i].getDocument().addDocumentListener(new DocumentListener() {
                    public void insertUpdate(DocumentEvent e) { calculate(false); }
                    public void removeUpdate(DocumentEvent e) { calculate(false); }
                    public void changedUpdate(DocumentEvent e) { calculate(false); }
                });
            }

            // 하단 상태/합계 표시 레이블
            status = new JLabel("금액을 입력하면 자동으로 계산됩니다.");
            status.setHorizontalAlignment(JLabel.CENTER);
            status.setSize(490, 24);
            status.setLocation(15, 64 + text.length * 28 + 6);
            add(status);

            // 계산: 버튼 클릭 / 입력 필드에서 Enter → 콤마 정렬까지 수행
            ActionListener doCalc = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    calculate(true);
                }
            };
            calcBtn.addActionListener(doCalc);
            source.addActionListener(doCalc);

            // 타이핑하는 동안 실시간으로 계산(입력 중이므로 콤마 재정렬은 생략)
            source.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { live(); }
                public void removeUpdate(DocumentEvent e) { live(); }
                public void changedUpdate(DocumentEvent e) { live(); }
                private void live() { if (!adjusting) calculate(false); }
            });

            // 초기화 버튼
            clearBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    clearAll();
                }
            });

            // 재고 제한 모드를 켜고 끌 때 재고칸 활성화 여부를 바꾸고 즉시 다시 계산
            limitBox.addItemListener(new ItemListener() {
                @Override
                public void itemStateChanged(ItemEvent e) {
                    boolean on = limitBox.isSelected();
                    for (JTextField s : stockTf) s.setEnabled(on);
                    calculate(false);
                }
            });
        }

        // 입력 금액을 권종별로 환산한다. format=true면 입력값을 천 단위 콤마로 정렬한다.
        private void calculate(boolean format) {
            String str = source.getText().trim(); // 입력된 금액 문자열 가져오기
            if (str.length() == 0) {               // 입력된 금액이 없음
                clearResult();
                status.setText("금액을 입력하면 자동으로 계산됩니다.");
                return;
            }

            // 입력칸은 필터로 숫자·콤마만 허용되므로 NaN(문자 입력)은 생기지 않는다.
            String digits = str.replace(",", "");
            if (digits.isEmpty()) { // 콤마만 입력된 경우
                clearResult();
                status.setText("금액을 입력하면 자동으로 계산됩니다.");
                return;
            }

            // 범위 초과 처리: 자리수가 아주 많아 long 범위도 넘으면 최대 금액으로 본다
            long parsed;
            try {
                parsed = Long.parseLong(digits);
            } catch (NumberFormatException ex) {
                parsed = Long.MAX_VALUE;
            }
            boolean clamped = parsed > MAX_MONEY;     // 최대 금액 초과 여부
            int money = (int) Math.min(parsed, MAX_MONEY); // 초과하면 최대 금액으로 자동 보정

            if (format) { // 계산 버튼/Enter 일 때만 콤마로 보기 좋게 정렬(보정된 값으로)
                adjusting = true;
                source.setText(String.format("%,d", money));
                adjusting = false;
            }

            boolean limited = limitBox.isSelected();
            int remain = money;                 // 남은 금액
            int totalBills = 0, totalCoins = 0; // 사용된 지폐/동전 개수
            for (int i = 0; i < unit.length; i++) {
                int give = remain / unit[i];                 // 해당 권종 개수 = 몫
                if (limited) {                               // 재고 제한: 보유량을 넘지 못함
                    int avail = readStock(i);
                    if (give > avail) give = avail;
                }
                remain -= give * unit[i];                    // 남은 금액 갱신

                tf[i].setText(String.valueOf(give));         // 정수 give를 문자열로 바꾸기
                won[i].setText(give > 0 ? String.format("%,d원", give * unit[i]) : "");
                Color c = give > 0 ? ONCOLOR : OFFCOLOR;     // 0이 아닌 권종만 강조
                tf[i].setForeground(c);
                won[i].setForeground(c);

                if (give > 0) {
                    if (isCoin[i]) totalCoins += give; else totalBills += give;
                }
            }

            String msg;
            if (remain > 0) { // 재고가 모자라 다 거슬러 주지 못한 경우
                msg = String.format("재고 부족! %,d원을 거슬러 줄 수 없습니다.", remain);
            } else {
                msg = String.format("총 %,d원 = 지폐 %d장 + 동전 %d개", money, totalBills, totalCoins);
            }
            if (clamped) { // 범위를 넘겨 자동 보정한 경우 안내를 덧붙인다
                msg = String.format("최대 %,d원까지 계산합니다. ", MAX_MONEY) + msg;
            }
            status.setText(msg);
        }

        // 수정된 재고 입력칸에서 보유 재고를 읽는다(비었으면 0, 아주 크면 최대치로 보정).
        private int readStock(int i) {
            String s = stockTf[i].getText().trim();
            if (s.isEmpty()) return 0;
            try {
                long v = Long.parseLong(s);
                return (int) Math.min(Math.max(v, 0), MAX_MONEY);
            } catch (NumberFormatException e) { // 자리수가 너무 많아 long도 초과
                return (int) MAX_MONEY;
            }
        }

        // 결과 칸만 비운다(입력은 유지).
        private void clearResult() {
            for (int i = 0; i < tf.length; i++) {
                tf[i].setText("");
                won[i].setText("");
            }
        }

        // 모든 입력/결과를 초기 상태로 되돌린다.
        private void clearAll() {
            adjusting = true;
            source.setText("");
            adjusting = false;
            clearResult();
            status.setText("금액을 입력하면 자동으로 계산됩니다.");
            source.requestFocusInWindow();
        }
    }

    // 입력 필터: 숫자(그리고 허용 시 콤마)만 입력되도록 막아 잘못된 입력을 원천 차단한다.
    private static class DigitFilter extends DocumentFilter {
        private final boolean allowComma;
        DigitFilter(boolean allowComma) { this.allowComma = allowComma; }

        private boolean ok(String s) {
            if (s == null) return true;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (Character.isDigit(c)) continue;
                if (allowComma && c == ',') continue;
                return false; // 숫자(콤마)가 아닌 문자는 거부
            }
            return true;
        }

        @Override
        public void insertString(FilterBypass fb, int off, String str, AttributeSet a)
                throws BadLocationException {
            if (ok(str)) super.insertString(fb, off, str, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String str, AttributeSet a)
                throws BadLocationException {
            if (ok(str)) super.replace(fb, off, len, str, a);
        }
    }

    public static void main(String[] args) {
        new MoneyChangerFrame();
    }
}
