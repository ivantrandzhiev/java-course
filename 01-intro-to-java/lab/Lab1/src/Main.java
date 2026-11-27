//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
    String[] arr1 = {"moodle.bg"};
    String[] arr2 = {"moodle.bg"};

    String result = DnsResolver.resolve(arr1, arr2, "moodle.bg");

    System.out.println(result);
}
