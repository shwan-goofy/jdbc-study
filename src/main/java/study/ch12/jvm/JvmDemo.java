package study.ch12.jvm;

import java.util.ArrayList;
import java.util.List;

/**
 * Ch12: JVM 구조와 GC를 눈으로 확인하는 간단한 데모다.
 * 실행: ./gradlew run --args="demo"
 */
public class JvmDemo {

	public static void main(String[] args) {
		printVmInfo();

		// 세대 가설 데모: 대부분의 객체는 짧게 산다
		// 만들어진 객체 대부분은 다음 Minor GC에서 회수된다
		System.out.println("\n== 단명 객체 100만 개 생성(GC 회수 대상) ==");
		for (int i = 0; i < 1_000_000; i++) {
			byte[] dead = new byte[100];   // 어디에도 참조되지 않는다. 다음 GC의 회수 대상
		}
		System.out.println("생성 완료. 참조가 없으므로 GC가 회수한다");

		// 오래 살아남는 객체 데모: 힙에 계속 살아있으면 Old 영역으로 승격된다
		System.out.println("\n== 오래 사는 객체 1000개 생성(스승격 대상) ==");
		List<byte[]> survivors = new ArrayList<>();
		for (int i = 0; i < 1_000; i++) {
			survivors.add(new byte[1000]);   // survivors가 계속 참조한다
		}
		System.out.println("survivors 참조가 살아있어 GC가 회수하지 못한다");
		System.out.println("survivors 크기: " + survivors.size());

		System.out.println("\n== 종료 전 메모리 상태 ==");
		Runtime rt = Runtime.getRuntime();
		System.out.printf("used=%.1f MB, total=%.1f MB, max=%.1f MB%n",
			(rt.totalMemory() - rt.freeMemory()) / 1048576.0,
			rt.totalMemory() / 1048576.0,
			rt.maxMemory() / 1048576.0);
	}

	private static void printVmInfo() {
		System.out.println("== JVM 정보 ==");
		System.out.println("java.version    = " + System.getProperty("java.version"));
		System.out.println("java.vm.name    = " + System.getProperty("java.vm.name"));
		System.out.println("java.vm.vendor  = " + System.getProperty("java.vm.vendor"));
		System.out.println("java.class.path 길이 = " + System.getProperty("java.class.path").length());
		// GC 정보
		System.out.println("\n== 가비지 컬렉터 ==");
		java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()
			.forEach(gc -> System.out.println(gc.getName()));
	}
}
