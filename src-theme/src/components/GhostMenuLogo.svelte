<script lang="ts">
    export let width = "180px";
    export let height = "60px";
    export let badgeFill = "var(--accent-color)";
    export let badgeTextFill = "var(--text-color)";
    export let badgeGroupClass = "";
</script>

<svg
    class="ghostmenu-logo"
    xmlns="http://www.w3.org/2000/svg"
    viewBox="0 0 180 60"
    aria-label="Ghost Menu"
    style={`width: ${width}; height: ${height};`}
>
    <defs>
        <slot name="defs" />
    </defs>

    <!-- Ghost icon -->
    <g transform="translate(2, 2)">
        <path d="M28 2C17.507 2 9 10.507 9 21v22l4.5-3.5 4.5 3.5 4.5-3.5 4.5 3.5 4.5-3.5 4.5 3.5 4.5-3.5 4.5 3.5V21C47 10.507 38.493 2 28 2Z"
              fill="white" opacity="0.93"/>
        <ellipse cx="20" cy="21" rx="3.5" ry="4.5" fill="#0a0010"/>
        <ellipse cx="36" cy="21" rx="3.5" ry="4.5" fill="#0a0010"/>
        <ellipse cx="21.2" cy="19.5" rx="1.3" ry="1.3" fill="white" opacity="0.65"/>
        <ellipse cx="37.2" cy="19.5" rx="1.3" ry="1.3" fill="white" opacity="0.65"/>
    </g>

    <!-- "Ghost" wordmark -->
    <text x="62" y="26" font-family="Inter, Arial, sans-serif" font-weight="700"
          font-size="20" fill="white" letter-spacing="-0.3">Ghost</text>

    <!-- Badge / "nextgen" pill -->
    <g class={badgeGroupClass}>
        <rect x="62" y="34" width="108" height="18" rx="4" fill={badgeFill}/>
        <text x="116" y="47" font-family="Inter, Arial, sans-serif" font-weight="600"
              font-size="10" fill={badgeTextFill} text-anchor="middle" letter-spacing="2">MENU</text>
    </g>
</svg>

<style>
    .ghostmenu-logo {
        display: block;
        flex: 0 0 auto;
        overflow: visible;
    }
</style>
