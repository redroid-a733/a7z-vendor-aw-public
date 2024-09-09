#
# Description
This package fix tether fail with upstream ppp0

# RootCase
The offload bpf program use redirect egress rather than neigh.
For each package from wlan0 to ppp0 before xmit_one, bpf
add 14byte mac head, and cause package error.

Maybe we need to implement tether offload for each type of interface,
but currently, we only use redirect neigh instead of egress.

# Source code
The **offload.o** was built from **offload.c**, and **offload.c** was copied
from android source code **packages/modules/Connectivity/bpf_progs/offload.c**.

Here is diff:

diff --git a/override_offload.c b/override_offload.c
index 2ec0792..6c0bb6a 100644
--- a/override_offload.c
+++ b/override_offload.c
@@ -108,6 +108,8 @@ DEFINE_BPF_MAP_GRW(tether_downstream64_map, HASH, TetherDownstream64Key, TetherD
 DEFINE_BPF_MAP_GRW(tether_upstream6_map, HASH, TetherUpstream6Key, Tether6Value, 64,
                     AID_NETWORK_STACK)

+static int (\*bpf_redirect_neigh)(\_\_u32 ifindex, struct bpf_redir_neigh \*params, int plen, \_\_u64 flags) = void\*)BPF_FUNC_redirect_neigh;
+
 static inline \_\_always_inline int do_forward6(struct \_\_sk_buff\* skb, const bool is_ethernet,
         const bool downstream) {
     // Must be meta-ethernet IPv6 frame
@@ -277,7 +279,7 @@ static inline \_\_always_inline int do_forward6(struct \_\_sk_buff\* skb, const bool
     // The redirect actually happens after the ebpf program has already terminated,
     // and can fail for example for mtu reasons at that point in time, but there's nothing
     // we can do about it here.
\-    return bpf_redirect(v->oif, 0 /\* this is effectively BPF_F_EGRESS \*/);
\+    return bpf_redirect_neigh(v->oif, NULL, 0x0, 0x0 /\* this is effectively BPF_F_NEIGH \*/);
 }

 DEFINE_BPF_PROG("schedcls/tether_downstream6_ether", AID_ROOT, AID_NETWORK_STACK,
@@ -544,7 +546,7 @@ static inline \_\_always_inline int do_forward4_bottom(struct \_\_sk_buff\* skb,
     // The redirect actually happens after the ebpf program has already terminated,
     // and can fail for example for mtu reasons at that point in time, but there's nothing
     // we can do about it here.
\-    return bpf_redirect(v->oif, 0 /\* this is effectively BPF_F_EGRESS \*/);
\+    return bpf_redirect_neigh(v->oif, NULL, 0x0, 0x0 /\* this is effectively BPF_F_NEIGH \*/);
 }

 static inline \_\_always_inline int do_forward4(struct \_\_sk_buff\* skb, const bool is_ethernet,

# Android build script
bpf {
    name: "offload.o",
    srcs: \["offload.c"],
    cflags: \[
        "-Wall",
        "-Werror",
    ],
    include_dirs: \[
        "packages/modules/Connectivity/bpf_progs",
    ],
}

# How to use
+ create Android.bp with content showed in **Android build script**
+ use command **mm -j** to build out offload.o
+ replace our **offload.o** with file located in **$ANDROID_PRODUCT_OUT/system/etc/bpf/offload.o**

