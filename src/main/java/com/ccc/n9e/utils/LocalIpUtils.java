package com.ccc.n9e.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

public class LocalIpUtils {
    // 排除的虚拟网卡名称（可根据实际环境扩展）
    private static final Set<String> EXCLUDE_NETWORK_INTERFACE_NAMES = new HashSet<String>() {{
        add("lo");       // Linux回环网卡
        add("docker0");  // Docker虚拟网卡
        add("vmnet");    // VMware虚拟网卡
        add("veth");     // 容器虚拟网卡
        add("tun");      // 隧道网卡
    }};

    /**
     * 获取本机第一个有效内网IPv4（非回环、非虚拟网卡、UP状态）
     *
     * @return 有效IP，兜底返回127.0.0.1
     */
    public static String getFirstValidLocalIp() {
        try {
            // 1. 遍历所有网络接口
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface ni = networkInterfaces.nextElement();
                // 2. 筛选条件1：排除虚拟网卡/回环网卡
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) {
                    continue;
                }
                // 筛选条件2：排除指定名称的虚拟网卡
                if (EXCLUDE_NETWORK_INTERFACE_NAMES.contains(ni.getName().toLowerCase())) {
                    continue;
                }

                // 3. 遍历网卡下的IP地址
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    // 4. 筛选条件3：仅保留IPv4，且非回环地址
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        // 可选：排除内网保留地址外的IP（如169.254.x.x）
                        if (!ip.startsWith("169.254.")) {
                            return ip;
                        }
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        // 兜底：返回回环地址
        return "127.0.0.1";
    }

    /**
     * 获取本机所有有效内网IPv4（多网卡场景）
     *
     * @return 所有有效IP集合
     */
    public static Set<String> getAllValidLocalIps() {
        Set<String> validIps = new HashSet<>();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface ni = networkInterfaces.nextElement();
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) {
                    continue;
                }
                if (EXCLUDE_NETWORK_INTERFACE_NAMES.contains(ni.getName().toLowerCase())) {
                    continue;
                }

                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress() && !addr.getHostAddress().startsWith("169.254.")) {
                        validIps.add(addr.getHostAddress());
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        // 兜底：添加回环地址
        if (validIps.isEmpty()) {
            validIps.add("127.0.0.1");
        }
        return validIps;
    }

    // 测试方法
    public static void main(String[] args) {
        System.out.println("第一个有效IP：" + getFirstValidLocalIp());
        System.out.println("所有有效IP：" + getAllValidLocalIps());
    }
}