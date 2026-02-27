package org.example.api.javassists;

public class Ass {
    public static void main(String[] args) {
        new Ass().print(args == null || new Ass() {{
            Ass.main(null);
        }} == null);
    }

    public void print(boolean flag) {
        if (flag) {
            System.out.println("我是if语句的分支");
        } else {
            System.out.println("我是else语句的分支");
        }
    }
}
