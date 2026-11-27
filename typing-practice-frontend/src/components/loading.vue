<template>
  <div class="loading" id="loading">
    <svg
        width="80"
        height="80"
        viewBox="0 0 50 50"
        xmlns="http://www.w3.org/2000/svg"
        role="img"
        aria-label="加载中">
      <circle
          cx="25" cy="25" r="19"
          fill="none"
          stroke="#e5e5e5"
          stroke-width="4"
      />

      <circle
          cx="25" cy="25" r="19"
          fill="none"
          stroke="#000000"
          stroke-width="4"
          stroke-linecap="round"
          stroke-dasharray="30 89.38"
      >
        <animateTransform
            attributeName="transform"
            type="rotate"
            from="0 25 25"
            to="360 25 25"
            dur="0.9s"
            repeatCount="indefinite"
        />
      </circle>
    </svg>

    <span class="loader-text">LOADING</span>
  </div>
</template>

<script>
export default {
    name: 'loading',
    methods : {
      in(next, parent) {
        let container = document.getElementById("loading");
        container.classList.remove("loading_out");
        setTimeout(() => {
          next();
          parent.check_loading();
        },750)
      },
      out() {
        let container = document.getElementById("loading");
        container.classList.add("loading_out");
      }
    }
  }
</script>

<style scoped src="../assets/styles/loading.css" />